import java.awt.BorderLayout;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import java.awt.GridLayout;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;  
import javax.swing.JLabel; 
import javax.swing.JTextField;
import java.awt.event.ActionListener;
import javax.swing.JOptionPane;

// MainWindow has to extend JFrame since it's gonna act like one
// has map panel, tabs for drivers, riders and rides, a save button, and a status label
public class MainWindow extends JFrame{
    private MapPanel panel;
    private DefaultTableModel driversTableModel;
    private DefaultTableModel ridersTableModel;
    private RidesTab ridesTab;

    private JTextField driverName;
    private JTextField driverPlate;
    private JTextField driverSeats;
    private JCheckBox driverLuxury;
    private JComboBox<String> driverZone;
    private JButton signupDriver;
    private JTextField riderName;
    private JButton signupRider;
    private JButton saveButton;
    private JLabel saveStatus;

    private static class TableModel extends DefaultTableModel {
        public TableModel(String[] columnNames) {
            super(columnNames, 0);
        }

        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    }

    public MainWindow(RideShare rideShare){
        setTitle("RideShare Dispatch");
        setSize(1100, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // now make the panel
        panel = new MapPanel(rideShare);
        add(panel, BorderLayout.CENTER);

        // put two tabs on the rights: drivers and riders.
        JPanel driversTab = new JPanel(new BorderLayout());
        String[] driverColumns = {"Id", "Name", "Zone", "Status", "Vehicle", "Rating"};
        driversTableModel = new TableModel(driverColumns);
        JTable driversTable = new JTable(driversTableModel);
        JScrollPane driversScroll = new JScrollPane(driversTable);
        driversTab.add(driversScroll, BorderLayout.CENTER);

        // make a signup form panel
        JPanel driverSignup = new JPanel(new BorderLayout());
        driverName = new JTextField();
        driverPlate = new JTextField();
        driverSeats = new JTextField();
        driverLuxury = new JCheckBox();
        signupDriver = new JButton("Sign up driver");

        driverZone = new JComboBox<String>();
        for (String zone: rideShare.getGraph().getZones()){
            driverZone.addItem(zone);
        }

        JPanel driverGrid = new JPanel(new GridLayout(0, 2));
        driverGrid.add(new JLabel("Name"));
        driverGrid.add(driverName);
        driverGrid.add(new JLabel("Zone"));
        driverGrid.add(driverZone);
        driverGrid.add(new JLabel("Plate"));
        driverGrid.add(driverPlate);
        driverGrid.add(new JLabel("Seats"));
        driverGrid.add(driverSeats);
        driverGrid.add(new JLabel("Luxury"));
        driverGrid.add(driverLuxury);

        driverSignup.add(driverGrid, BorderLayout.CENTER);
        driverSignup.add(signupDriver, BorderLayout.PAGE_END);
        driversTab.add(driverSignup, BorderLayout.PAGE_END);

        // do the same for riders
        JPanel ridersTab = new JPanel(new BorderLayout());
        String[] riderColumns = {"Id", "Name", "Rating"};
        ridersTableModel = new TableModel(riderColumns);
        JTable ridersTable = new JTable(ridersTableModel);
        JScrollPane ridersScroll = new JScrollPane(ridersTable);
        ridersTab.add(ridersScroll, BorderLayout.CENTER);

        // make another signup form panel
        riderName = new JTextField();
        signupRider = new JButton("Sign up rider"); 

        JPanel riderSignup = new JPanel(new BorderLayout());
        riderSignup.add(new JLabel("Name"), BorderLayout.LINE_START);
        riderSignup.add(riderName, BorderLayout.CENTER);
        riderSignup.add(signupRider, BorderLayout.PAGE_END);
        ridersTab.add(riderSignup, BorderLayout.PAGE_END);

        // make a JTabbedPane that holds riders and drivers
        JTabbedPane pane = new JTabbedPane();
        pane.addTab("Drivers", driversTab);
        pane.addTab("Riders", ridersTab);
        // Rides tab after the Riders tab
        ridesTab = new RidesTab();
        pane.addTab("Rides", ridesTab);
        add(pane, BorderLayout.LINE_END);

        // make a saved button
        saveButton = new JButton("Save");
        add(saveButton, BorderLayout.PAGE_START);

        // make a status label
        saveStatus = new JLabel("Ready.");
        add(saveStatus, BorderLayout.PAGE_END);

        // finally make the window visible
        setVisible(true);
    }

    // clears and refills the tables, repaints the map (on the edt)
    // replaces the rows of borht tables with drivers and riders in the model, and repaints the map.
    public void showRideShare(RideShare rideShare){
        // do the replacement with drivers table
        // first remove the old rows by calling setRowCount(0) on its DefaultTableModel
        driversTableModel.setRowCount(0);
        // call addRow once for each driver, passing an array with one value per column.
        for(Driver driver: rideShare.allDrivers()){
            String availability;
            if (driver.isAvailable()){
                availability = "AVAILABLE";
            }
            else{
                availability = "UNAVAILABLE";
            }
            // the fields for the drivers
            Object[] row = {driver.getId(), driver.getName(), driver.getZone(),
            availability, driver.getVehicle().toString(), String.format("%.2f", driver.getRating())};
            driversTableModel.addRow(row);
        }

        // now do the same for the riders table
        ridersTableModel.setRowCount(0);
        // call addRow once for each rider, passing an array with one value per column.
        for (Rider rider : rideShare.allRiders()) {
            Object[] row = {rider.getId(), rider.getName(), String.format("%.2f", rider.getRating())};
            ridersTableModel.addRow(row);
        }
        
        // update the ride table with the open rides
        ridesTab.showRides(rideShare.allRides(), rideShare);

        // now we can repaint
        panel.repaint();
    }

    public RidesTab getRidesTab(){
        return ridesTab;
    }

    // registers the listener on the signuprider button
    public void onSignUpRider(ActionListener listener){
        signupRider.addActionListener(listener);
    }

    // returns the text in the name field
    public String getRiderFormName(){
        return riderName.getText();
    }

    // empties the rider form
    public void clearRiderForm(){
        riderName.setText("");
    }

    // registers the listener on teh sign up driver button
    public void onSignUpDriver(ActionListener listener){
        signupDriver.addActionListener(listener);
    }

    // return the name
    public String getDriverFormName(){
        return driverName.getText();
    }
    
    // return the zone
    public String getDriverFormZone(){
        return (String) driverZone.getSelectedItem();
    }

    // return the plate
    public String getDriverFormPlate(){
        return driverPlate.getText();
    }

    // return the seats
    public String getDriverFormSeats(){
        return driverSeats.getText();
    }

    // return if luxury or not
    public boolean isDriverFormLuxuryChecked(){
        return driverLuxury.isSelected();
    }

    // empties the driver form
    public void clearDriverForm(){
        driverName.setText("");
        driverPlate.setText(""); 
        driverSeats.setText("");
        driverLuxury.setSelected(false);
    }

    // shows the message in a JOptionPane error dialog
    public void showError(String message){
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    // add a listener for the save button
    public void onSave(ActionListener listener){
        saveButton.addActionListener(listener);
    }

    // enables or disables the save button
    public void setSaveEnabled(boolean enabled){
        saveButton.setEnabled(enabled);
    }

    // sets the text of the status label
    public void showSaveStatus(String message){
        saveStatus.setText(message);
    }
}