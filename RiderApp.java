import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.SwingUtilities;

// sends a request and only redraws when the server pushes a status
public class RiderApp {
    private final RiderConnection connection;
    private final RiderWindow window;
    private boolean inStatus = false;
    private List<String[]> rides = new ArrayList<>();
    private String[] current;

    public static void main(String[] args) {
        RiderConnection connection;
        try {
            connection = new RiderConnection("localhost", 5051);
        } catch (IOException e) {
            System.out.println("Could not connect: " + e.getMessage());
            return;
        }
        RiderConnection conn = connection;
        SwingUtilities.invokeLater(() -> new RiderApp(conn));
    }

    public RiderApp(RiderConnection connection) {
        this.connection = connection;
        window = new RiderWindow();
        window.onLogin(e -> login());
        window.onSignUp(e -> signUp());
        window.onRequest(e -> request());
        window.onRate(e -> rate());

        // lines arrive on the reader thread; handle each one on the EDT, in order
        connection.listen(line -> SwingUtilities.invokeLater(() -> handle(line)));
    }

    private void login() {
        connection.send("LOGIN," + window.getLoginId());
    }

    private void signUp() {
        String name = window.getSignUpName();
        if (name.contains(",")) {
            window.showMessage("Fields cannot contain a comma");
            return;
        }
        connection.send("SIGNUP," + name);
    }

    private void request(){
        String[] fields = {window.getRequestType(), window.getPickup(), window.getDropoff(), window.getPartySize()};
        for (String field : fields) {
            if (field.contains(",")) {
                window.showMessage("Fields cannot contain a comma");
                return;
            }
        }
        connection.send("REQUEST," + fields[0] + "," + fields[1] + "," + fields[2] + "," + fields[3]);
    }

    private void rate(){
        int rideId = window.getSelectedRideId();
        if (rideId == -1){
            return;
        }
        
        int stars = window.askStars();
        if (stars == -1){
            return;
        }
        connection.send("RATE," + rideId + "," + stars);
    }

    // handles one line from the server, on the EDT; null means the connection closed
    private void handle(String line) {
        if (line == null) {
            window.showDisconnected();
        } 
        else if (line.startsWith("WELCOME,")) {
            String[] parts = line.split(",", 3);
            window.showMain(parts[1], parts[2]);
        } 
        else if (line.startsWith("ZONES,")){
            String[] parts = line.split(",");

            List<String> zones = new ArrayList<>();
            for (int i = 1; i < parts.length; i++){
                zones.add(parts[i]);
            }
            window.setZones(zones);
        }
        else if (inStatus) {
            statusLine(line);
        } else if (line.equals("STATUS")) {
            current = null;
            inStatus = true;
            rides = new ArrayList<>();
        }
        else if (line.startsWith("ERROR,")) {
            window.showMessage(line.substring("ERROR,".length()));
        }
    }

    // gives the status
    private void statusLine(String line) {
        if (line.equals("END")) {
            inStatus = false;
            window.showStatus(rides, current);
        }
        else if (line.startsWith("RIDE,")) {
            String[] parts = line.split(",", -1);
            rides.add(new String[] {parts[1], parts[3], parts[4], parts[5], parts [9], parts[7], parts[8], parts[2]});

            // if there's no current ride, make it this ride if it's active
            if (current == null && !parts[2].equals("COMPLETED")){
                current = parts;
            }
        }
    }
}
