import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.SwingUtilities;

// sends a request and only redraws when the server pushes a status
public class DriverApp {
    private final DriverConnection connection;
    private final DriverWindow window;

    // state of the status that is arriving line by line (touched only on the EDT)
    private boolean inStatus = false;
    private String availability = null;
    private List<String[]> rides = new ArrayList<>();
    private String[] current;
    private List<String[]> completed;
    private String shownAvailability = "UNAVAILABLE";

    public static void main(String[] args) {
        DriverConnection connection;
        try {
            connection = new DriverConnection("localhost", 5050);
        } catch (IOException e) {
            System.out.println("Could not connect: " + e.getMessage());
            return;
        }
        DriverConnection conn = connection;
        SwingUtilities.invokeLater(() -> new DriverApp(conn));
    }

    public DriverApp(DriverConnection connection) {
        this.connection = connection;
        window = new DriverWindow();
        window.onLogin(e -> login());
        window.onSignUp(e -> signUp());
        window.onToggleAvailability(e -> toggleAvailability());
        
        // sends the claim
        window.onClaim(e -> claim());

        // sends start
        window.onStart(e -> start());

        //sends complete
        window.onComplete(e -> complete());

        // sends rate
        window.onRate(e -> rate());

        // lines arrive on the reader thread; handle each one on the EDT, in order
        connection.listen(line -> SwingUtilities.invokeLater(() -> handle(line)));
    }

    // private methods that only send a request
    private void claim(){
        int id = window.getOpenRideId();
        if (id == -1){
            return;
        }
        connection.send("CLAIM," + id);
    }

    private void start(){
        connection.send("START");
    }

    private void complete(){
        connection.send("COMPLETE");
    }

    private void rate(){
        int id = window.getCompletedRideId();
        if (id == -1){
            return;
        }

        int stars = window.askStars();
        if (stars == -1){
            return;
        }
        connection.send("RATE," + id + "," + stars);
    }

    private void login() {
        connection.send("LOGIN," + window.getLoginId());
    }

    private void signUp() {
        String[] fields = {window.getSignUpName(), window.getSignUpZone(),
                window.getSignUpPlate(), window.getSignUpSeats()};
        for (String field : fields) {
            if (field.contains(",")) {
                window.showMessage("Fields cannot contain a comma");
                return;
            }
        }
        connection.send("SIGNUP," + fields[0] + "," + fields[1] + "," + fields[2] + ","
                + fields[3] + "," + window.isSignUpLuxury());
    }

    // the window changes only when the next status arrives
    private void toggleAvailability() {
        connection.send(shownAvailability.equals("AVAILABLE") ? "UNAVAILABLE" : "AVAILABLE");
    }

    // handles one line from the server, on the EDT; null means the connection closed
    private void handle(String line) {
        if (line == null) {
            window.showDisconnected();
        } else if (inStatus) {
            statusLine(line);
        } else if (line.equals("STATUS")) {
            current = null;
            completed = new ArrayList<>();
            inStatus = true;
            availability = null;
            rides = new ArrayList<>();
        } else if (line.startsWith("WELCOME,")) {
            String[] parts = line.split(",", 3);
            window.showMain(parts[1], parts[2]);
        } else if (line.startsWith("ERROR,")) {
            window.showMessage(line.substring("ERROR,".length()));
        }
    }

    // builds the line for the status
    private void statusLine(String line) {
        if (line.equals("END")) {
            inStatus = false;
            shownAvailability = availability;
            window.showStatus(availability, current, rides, completed);
        } else if (availability == null) {
            availability = line;
        } else if (line.startsWith("RIDE,")) {
            String[] parts = line.split(",", -1);
            rides.add(new String[] {parts[1], parts[2], parts[3], parts[4], parts[5], parts[6], parts[7]});
        }
        else if (line.startsWith("CURRENT,")){
            String[] parts = line.split(",", -1);
            current = new String[] {parts[1], parts[2], parts[3], parts[4], parts[5], parts[6], parts[7]};
        }
        else if (line.startsWith("DONE,")){
            String[] parts = line.split(",", -1);
            completed.add(new String[] {parts[1], parts[2], parts[3], parts[4]});
        }
    }
}
