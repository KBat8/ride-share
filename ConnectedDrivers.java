import java.util.HashSet;
import java.util.List;
import java.util.Set;

// the logged-in drivers
// Lock order is always ConnectedDrivers -> RideShare
public class ConnectedDrivers {
    private final RideShare rideShare;
    private final Set<DriverSession> loggedIn = new HashSet<>();

    public ConnectedDrivers(RideShare rideShare) {
        this.rideShare = rideShare;
    }

    // adds a driver and sends them welcome and their status
    // returns false if the driver is already logged in
    public synchronized boolean logIn(DriverSession session) {
        if (!loggedIn.add(session)) {
            return false;
        }
        Driver driver = session.getDriver();
        send(session, "WELCOME," + driver.getId() + "," + driver.getName() + "\n" + status(driver));
        return true;
    }

    // removes the driver's session
    public synchronized void logOut(DriverSession session) {
        loggedIn.remove(session);
    }

    // sends every logged-in driver their updated status
    // this is the push
    public synchronized void sendStatuses() {
        for (DriverSession session : loggedIn) {
            send(session, status(session.getDriver()));
        }
    }

    // one print call per message, so a message is never split by another thread's write
    private void send(DriverSession session, String text) {
        session.getOut().print(text);
        session.getOut().flush();
    }

    // STATUS, availability, RIDE lines, END. The lock on rideShare gives one consistent snapshot.
    private String status(Driver driver) {
        StringBuilder sb = new StringBuilder("STATUS\n");
        synchronized (rideShare) {
            // available line
            sb.append(driver.isAvailable() ? "AVAILABLE" : "UNAVAILABLE").append("\n");

            // if the driver has a current ride, add a current line
            Ride r = driver.getCurrRide();
            if (r != null){
                sb.append("CURRENT," + r.getId() + "," + r.getState().name() + "," + r.getRider().getName()
                + "," + String.format("%.2f", r.getRider().getRating()) + "," + r.getPickupZone() + "," + r.getDropoffZone()
                + "," + r.getPartySize() + "\n");
            }

            // makes the ride line
            List<Ride> rides = rideShare.openRidesFor(driver);
            for (Ride ride : rides) {
                int miles = rideShare.milesFor(driver, ride);

                // the actual line
                sb.append("RIDE," + ride.getId() + "," + ride.getRider().getName() + ","
                + String.format("%.2f", ride.getRider().getRating()) + ","
                + ride.getPickupZone() + "," + ride.getDropoffZone() + ","
                + miles + "," + String.format("%.2f", rideShare.fare(ride)) + "\n");
            }

            for (Ride done: rideShare.completedRidesFor(driver)){
                sb.append("DONE," + done.getId() + "," + done.getRider().getName() + ","
            + done.getPickupZone() + "," + done.getDropoffZone() + "\n");
            }
        }
        return sb.append("END\n").toString();
    }
}
