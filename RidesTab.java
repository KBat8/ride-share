import module java.desktop;
import java.util.List;

/**
 * The Rides tab of the server's window: a table of the open rides
 */
public class RidesTab extends JPanel {
    private final DefaultTableModel rows = new DefaultTableModel(
    new String[] {"Id", "Type", "State", "Rider Name", "Driver name", "Pickup Zone", "Destination Zone", "Party Size", "Miles", "Fare"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    public RidesTab() {
        super(new BorderLayout());

        add(new JScrollPane(new JTable(rows)), BorderLayout.CENTER);
    }

    /** Shows the rides in the table, in order. */
    public void showRides(List<Ride> rides, RideShare rideShare) {
        rows.setRowCount(0);
        for (Ride ride : rides) {
            String driverName = "-";
            if (ride.getDriver() != null){
                driverName = ride.getDriver().getName();
            }
            rows.addRow(new Object[] {
                ride.getId(), ride.typeName(), ride.getState().name().replace('_',' '), ride.getRider().getName(),
                driverName, ride.getPickupZone(), ride.getDropoffZone(), ride.getPartySize(),
                rideShare.miles(ride), String.format("%.2f", rideShare.fare(ride))
            });
        }
    }
}