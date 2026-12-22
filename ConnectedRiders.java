import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.ArrayList;
import java.util.Collections;

// the logged-in riders
// Lock order is always connected riders -> RideShare
public class ConnectedRiders {
    private final RideShare rideShare;
    private final Set<RiderSession> loggedIn = new HashSet<>();

    public ConnectedRiders(RideShare rideShare) {
        this.rideShare = rideShare;
    }

    // adds a rider and sends them welcome and their status
    // returns false if the rider is already logged in
    public synchronized boolean logIn(RiderSession session) {
        if (!loggedIn.add(session)) {
            return false;
        }
        Rider rider = session.getRider();
        send(session, "WELCOME," + rider.getId() + "," + rider.getName() + 
        "\n" + zonesLine() + status(rider));
        return true;
    }

    private String zonesLine(){
        List<String> zones = new ArrayList<String>(rideShare.getGraph().getZones());
        Collections.sort(zones);
        return "ZONES," + String.join(",", zones) + "\n";
    }

    // removes a rider
    public synchronized void logOut(RiderSession session) {
        loggedIn.remove(session);
    }

    // sends every logged-in rider their updated status
    public synchronized void sendStatuses() {
        for (RiderSession session : loggedIn) {
            send(session, status(session.getRider()));
        }
    }

    // one print call per message, so a message is never split by another thread's write
    private void send(RiderSession session, String text) {
        session.getOut().print(text);
        session.getOut().flush();
    }

    // STATUS, availability, RIDE lines, END. 
    // The lock on rideShare gives one consistent snapshot.
    private String status(Rider rider) {
        StringBuilder sb = new StringBuilder("STATUS\n");
        synchronized (rideShare) {
            for (Ride ride : rideShare.ridesOf(rider)){
                Driver driver = ride.getDriver();
                int miles = rideShare.miles(ride);
                sb.append("RIDE," + ride.getId() + "," + ride.getState().name() + "," + ride.type() + ","
                + ride.getPickupZone() + "," + ride.getDropoffZone() + "," + ride.getPartySize() + "," + miles + "," 
                + String.format("%.2f", ride.fare(miles)) + ",");

                // append the driver fields
                if (driver == null) {
                    sb.append("-,-,-");
                }
                else {
                    sb.append(driver.getName()).append(",").append(String.format("%.2f", driver.getRating()))
                    .append(",").append(driver.getVehicle().getPlate());
                }
                sb.append("\n");
            }
        return sb.append("END\n").toString();
        }
    }
}
