import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

// serves one driver connection
// runs once per connected driver and reads their requests line by line.
public class DriverHandler implements Runnable {
    private final Socket socket;
    private final RideShare rideShare;
    private final ConnectedDrivers connected;
    private final ConnectedRiders connectedR;
    private final ServerLog log;
    private final RideShareListener listener;

    public DriverHandler(Socket socket, RideShare rideShare, ConnectedDrivers connected, 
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
        log.write("Driver app connected: " + address);
        DriverSession session = null; // set only when a driver logged in on THIS connection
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
            Ride ride;
            RideState state;
            if (session != null) {
                ride = session.getDriver().getCurrRide();
                state = null;
                if (ride != null){
                    state = ride.getState();
                }

                // log out first so server doesn't write status to the closed connection
                connected.logOut(session);
                rideShare.disconnectDriver(session.getDriver());

                // say the effects of the driver disconnect
                String effect = "no current ride";
                if (state == RideState.CLAIMED){
                    effect = "claimed ride " + ride.getId() + " is reopened";
                }
                else if (state == RideState.IN_PROGRESS){
                    effect = "ride " + ride.getId() + " was completed and driver is unavailable, " + effect;
                }
                log.write(effect);
                sendStatuses();
            }
            try {
                socket.close();
            } catch (IOException e) {
                // nothing more to do
            }
            log.write("Driver app disconnected: " + address);
        }
    }

    // writes the success line
    private void sendStatuses(){
        connected.sendStatuses();
        connectedR.sendStatuses();
        listener.rideShareChanged();
    }

    // splits on commas
    // checks login rukes
    // then a switch on the first word
    private DriverSession handle(String line, DriverSession session, PrintWriter out) {
        String[] parts = line.split(",", -1);
        String command = parts[0];

        // AVAILABLE / UNAVAILABLE before a login
        // also claim, start, complete, rate
        if (session == null && (command.equals("AVAILABLE") || command.equals("UNAVAILABLE") 
        || command.equals("CLAIM") || command.equals("START") || command.equals("COMPLETE")
        || command.equals("RATE"))) {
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
            // needs 2 parts and a whole number id, otherwise it's a bad request
            case "CLAIM":{
                if (parts.length != 2){
                    error(out, "Bad request: " + line); 
                    return session;
                }
                Driver driver;
                int id;
                try{
                    driver = session.getDriver();
                    id = Integer.parseInt(parts[1]);
                    rideShare.claim(driver, id);
                }
                catch (NumberFormatException e){
                    error(out, "Bad request: " + line); 
                    return session;
                }
                catch (IllegalArgumentException e){
                    error(out, e.getMessage());
                    return session;
                }
                log.write("Driver " + driver.getId() + " claimed ride "  + id);
                sendStatuses();
                return session;
            }
            // needs exactly 1 part
            case "START":{
                if (parts.length != 1) {
                    error(out, "Bad request: " + line);
                    return session;
                }
                Driver driver = session.getDriver();
                try {
                    rideShare.start(driver);
                } 
                catch (IllegalArgumentException e) {
                    error(out, e.getMessage());
                    return session;
                }
                // start succeeded, so the driver's current ride is set
                int rideID = driver.getCurrRide().getId();
                log.write("Driver " + driver.getId() + " started ride "  + rideID);
                sendStatuses();
                return session;
            }
            // needs exactly 1 part
            case "COMPLETE":{
                if (parts.length != 1) {
                    error(out, "Bad request: " + line);
                    return session;
                }
                Driver driver = session.getDriver();
                Ride current = driver.getCurrRide(); // may be null, so don't call getId() yet
                try {
                    rideShare.complete(driver);
                } 
                catch (IllegalArgumentException e) {
                    error(out, e.getMessage());
                    return session;
                }
                // complete succeeded, so there was a ride
                log.write("Driver " + driver.getId() + " completed ride "  + current.getId());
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
                    rideShare.rateRider(session.getDriver(), id, stars);
                } 
                catch (NumberFormatException e) {
                    error(out, "Bad request: " + line);
                    return session;
                } 
                catch (IllegalArgumentException e) {
                    error(out, e.getMessage());
                    return session;
                }
                log.write("Driver " + session.getDriver().getId() + " rates rider from ride " + id + " with " + stars + " stars");
                sendStatuses();
                return session;
            }
            case "AVAILABLE":
            case "UNAVAILABLE":{
                if (parts.length != 1) {
                    error(out, "Bad request: " + line);
                    return session;
                }
                rideShare.setAvailable(session.getDriver(), command.equals("AVAILABLE"));
                log.write("Driver " + session.getDriver().getId() + " is " + command);
                sendStatuses();
                return session;
            }
            default:
                error(out, "Unknown request: " + command); 
                return session;
        }
    }

    private DriverSession login(String line, String[] parts, PrintWriter out) {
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
        Driver driver;
        try {
            driver = rideShare.findDriver(id);
        } catch (UserNotFoundException e) {
            error(out, e.getMessage()); 
            return null;
        }
        DriverSession session = new DriverSession(driver, out);
        if (!connected.logIn(session)) {
            error(out, "Driver " + id + " is already connected"); 
            return null;
        }

        log.write("Driver " + driver.getId() + "with name " + driver.getName() + "logged in");
        return session;
    }

    private DriverSession signUp(String line, String[] parts, PrintWriter out) {
        if (parts.length != 6 || !(parts[5].equals("true") || parts[5].equals("false"))) {
            error(out, "Bad request: " + line); 
            return null;
        }
        int seats;
        try {
            seats = Integer.parseInt(parts[4]);
        } catch (NumberFormatException e) {
            error(out, "Invalid seat count: " + parts[4]); 
            return null;
        }
        Driver driver;
        try {
            driver = rideShare.signUpDriver(parts[1], parts[2], parts[3], seats, parts[5].equals("true"));
        } catch (IllegalArgumentException e) {
            error(out, e.getMessage()); 
            return null;
        }
        DriverSession session = new DriverSession(driver, out);
        connected.logIn(session); // a new driver cannot already be connected
        listener.rideShareChanged(); // the Drivers tab has a new row

        log.write("Driver " + driver.getId() + "with name " + driver.getName() + "signed up");
        return session;
    }

    // sends the right error for each bad request
    private void error(PrintWriter out, String message) {
        out.print("ERROR," + message + "\n");
        out.flush();
    }
}
