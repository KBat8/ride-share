import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

// serves one rider connection
// runs once per connected rider and reads their requests line by line.
public class RiderHandler implements Runnable {
    private final Socket socket;
    private final RideShare rideShare;
    private final ConnectedDrivers connected;
    private final ConnectedRiders connectedR;
    private final ServerLog log;
    private final RideShareListener listener;

    public RiderHandler(Socket socket, RideShare rideShare, ConnectedDrivers connected, 
    ConnectedRiders connectedR,ServerLog log, RideShareListener listener) {
        this.socket = socket;
        this.rideShare = rideShare;
        this.connected = connected;
        this.connectedR = connectedR;
        this.log = log;
        this.listener = listener;
    }

    // opens the streams
    // reads the lines in a loop
    // logs each one and calls handle()
    @Override
    public void run() {
        String address = String.valueOf(socket.getRemoteSocketAddress());
        log.write("Rider app connected: " + address);
        RiderSession session = null; // set only when a rider logged in on THIS connection
        try (BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
             PrintWriter out = new PrintWriter(socket.getOutputStream())) {
            String line;
            while ((line = in.readLine()) != null) {
                log.write(address + ": " + line);
                session = handle(line, session, out);
            }
        } catch (IOException e) {
            // treated like the end of the stream
            log.write("connection error " + e.getMessage());
        } finally {
            if (session != null) {
                connectedR.logOut(session);
                connected.sendStatuses();
                connectedR.sendStatuses();                         
                listener.rideShareChanged();
            }
            try {
                socket.close();
            } catch (IOException e) {
                // nothing more to do
            }
            log.write("Rider app disconnected: " + address);
        }
    }

    // writes the success line
    private void sendStatuses(){
        connected.sendStatuses();
        connectedR.sendStatuses();
        listener.rideShareChanged();
    }

    / // splits on commas
    // checks login rukes
    // then a switch on the first word
    private RiderSession handle(String line, RiderSession session, PrintWriter out) {
        String[] parts = line.split(",", -1);
        String command = parts[0];

        // request and rate
        if (session == null && (command.equals("REQUEST") || command.equals("RATE"))) {
            error(out, "Not logged in");
            return session;
        }
        // rate before a login
        // LOGIN / SIGNUP after a login
        if (session != null && (command.equals("LOGIN") || command.equals("SIGNUP"))) {
            error(out, "Already logged in");
            return session;
        }

        switch (command) {
            case "LOGIN":{
                return login(line, parts, out);
            }
            case "SIGNUP":{
                return signUp(line, parts, out);
            }
            // needs 5 parts and a whole number party size, otherwise bad request
            case "REQUEST":{
                if (parts.length != 5){
                    error(out, "Bad request: " + line); 
                    return session;
                }
                int partySize;
                try{
                    partySize = Integer.parseInt(parts[4]);
                }
                catch (NumberFormatException e){
                    error(out, "Bad request: " + line); 
                    return session;
                }
                Ride ride;
                try{
                    ride = rideShare.request(session.getRider().getId(), parts[1], parts[2], parts[3], partySize);
                }
                catch (IllegalArgumentException e){
                    error(out, e.getMessage());
                    return session;
                }
                catch (UserNotFoundException e){
                    error(out, e.getMessage());
                    return session;
                }
                log.write("Rider " + session.getRider().getId() + " requested ride " + ride.getId());
                sendStatuses();
                return session;
            }
            // needs 3 parts and a whole number ride id and stars
        case "RATE":{
                if (parts.length != 3) {
                    error(out, "Bad request: " + line);
                    return session;
                }
                int id;
                int stars;
                try {
                    id = Integer.parseInt(parts[1]);
                    stars = Integer.parseInt(parts[2]);
                    rideShare.rateDriver(session.getRider(), id, stars);
                } 
                catch (NumberFormatException e) {
                    error(out, "Bad request: " + line);
                    return session;
                } 
                catch (IllegalArgumentException e) {
                    error(out, e.getMessage());
                    return session;
                }
                log.write("Rider " + session.getRider().getId() + " rates driver from ride " + id + " with " + stars + " stars");
                sendStatuses();
                return session;
        }
            default:
                error(out, "Unknown request: " + command); 
                return session;
        }
    }

    private RiderSession login(String line, String[] parts, PrintWriter out) {
        int id;
        try {
            if (parts.length != 2) {
                throw new NumberFormatException();
            }
            id = Integer.parseInt(parts[1]);
        } catch (NumberFormatException e) {
            error(out, "Bad request: " + line); 
            return null;
        }
        Rider rider;
        try {
            rider = rideShare.findRider(id);
        } catch (UserNotFoundException e) {
            error(out, e.getMessage()); 
            return null;
        }
        RiderSession session = new RiderSession(rider, out);
        if (!connectedR.logIn(session)) {
            error(out, "Rider " + id + " is already connected"); 
            return null;
        }
        log.write("Rider " + rider.getId() + "with name " + rider.getName() + "logged in");
        return session;
    }

    private RiderSession signUp(String line, String[] parts, PrintWriter out) {
        if (parts.length != 2) {
            error(out, "Bad request: " + line); 
            return null;
        }

        Rider rider;
        try {
            rider = rideShare.signUpRider(parts[1]);
        } catch (IllegalArgumentException e) {
            error(out, e.getMessage()); 
            return null;
        }
        RiderSession session = new RiderSession(rider, out);
        connectedR.logIn(session); // a new rider cannot already be connected
        listener.rideShareChanged(); // the rider tab has a new row

        log.write("Rider " + rider.getId() + "with name " + rider.getName() + "signed up");
        return session;
    }

    // sends the right error for each bad request
    private void error(PrintWriter out, String message) {
        out.print("ERROR," + message + "\n");
        out.flush();
    }
}
