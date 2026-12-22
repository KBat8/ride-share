import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.ActionListener;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import javax.swing.ListSelectionModel;
import javax.swing.BorderFactory;
import javax.swing.JOptionPane;

// the windows of the driver app. Every method must be called on the EDT.
public class DriverWindow {
    private final JFrame loginFrame = new JFrame("Driver login");
    private final JTextField idField = new JTextField(10);
    private final JButton loginButton = new JButton("Log in");
    private final JButton openSignUpButton = new JButton("Sign up");
    private final JLabel loginMessage = new JLabel(" ");

    private JDialog signUpDialog;
    private final JTextField nameField = new JTextField(12);
    private final JTextField zoneField = new JTextField(12);
    private final JTextField plateField = new JTextField(12);
    private final JTextField seatsField = new JTextField(12);
    private final JCheckBox luxuryBox = new JCheckBox();
    private final JButton signUpButton = new JButton("Sign up");
    private final JLabel signUpMessage = new JLabel(" ");

    private JFrame mainFrame;
    private final JLabel availabilityLabel = new JLabel("...");
    private final JButton availabilityButton = new JButton("...");
    private final JLabel mainMessage = new JLabel(" ");
    private final DefaultTableModel ridesModel = new DefaultTableModel(
            new String[] {"Ride Id", "Rider", "Rating", "Pickup", "Destination", "Miles", "Fare"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    // the open rides table
    private final JTable openRidesTable = new JTable(ridesModel);
    private final JButton claimButton = new JButton("Claim");
    private boolean claimAllowed;
    private boolean rateAllowed = true; // this is only set tp false when the connection closes

    // the panel and parts for the current rides panel
    private final JLabel currentLabel = new JLabel(" ");
    private final JButton startButton = new JButton("Start");
    private final JButton completeButton = new JButton("Complete");

    // the completed rides table
    private final DefaultTableModel completedModel = new DefaultTableModel(
        new String[] {"Ride Id", "Rider", "Pickup", "Destination"}, 0){
            @Override
            public boolean isCellEditable(int row, int column){
                return false;
            }
        };
    private final JTable completedRidesTable = new JTable(completedModel);
    private final JButton rateButton = new JButton("Rate");

    public DriverWindow() {
        // makes the button disabled
        claimButton.setEnabled(false);
        rateButton.setEnabled(false);
        startButton.setEnabled(false);
        completeButton.setEnabled(false);

        // row selection listener for the open rides table
        openRidesTable.getSelectionModel().addListSelectionListener(event -> {
            // ignore events while the user is still dragging/clicking
            if (!event.getValueIsAdjusting()){
                updateButtons();
            }
        });

        // row selection listener for the completed rides table
        completedRidesTable.getSelectionModel().addListSelectionListener(event -> {
            // ignore events while the user is still dragging/clicking
            if (!event.getValueIsAdjusting()){
                updateButtons();
            }
        });

        loginFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        JPanel top = new JPanel(new FlowLayout());
        top.add(new JLabel("Driver id"));
        top.add(idField);
        JPanel buttons = new JPanel(new FlowLayout());
        buttons.add(loginButton);
        buttons.add(openSignUpButton);
        loginFrame.add(top, BorderLayout.PAGE_START);
        loginFrame.add(buttons, BorderLayout.CENTER);
        loginFrame.add(loginMessage, BorderLayout.PAGE_END);
        openSignUpButton.addActionListener(e -> openSignUp());
        loginFrame.pack();
        loginFrame.setSize(Math.max(loginFrame.getWidth(), 350), loginFrame.getHeight() + 20);
        loginFrame.setLocationRelativeTo(null);
        loginFrame.setVisible(true);
    }

    // login window and sign-up form

    public void onLogin(ActionListener listener) {
        loginButton.addActionListener(listener);
        idField.addActionListener(listener); // Enter also logs in
    }

    public String getLoginId() {
        return idField.getText().trim();
    }

    public void onSignUp(ActionListener listener) {
        signUpButton.addActionListener(listener);
    }

    public String getSignUpName() {
        return nameField.getText().trim();
    }

    public String getSignUpZone() {
        return zoneField.getText().trim();
    }

    public String getSignUpPlate() {
        return plateField.getText().trim();
    }

    public String getSignUpSeats() {
        return seatsField.getText().trim();
    }

    public boolean isSignUpLuxury() {
        return luxuryBox.isSelected();
    }

    // both of the gets read column 0 of the selected row and parse it to an int
    // both return -1 if no row is selectced
    public int getOpenRideId(){
        int selectedRow = openRidesTable.getSelectedRow();
        if (selectedRow != -1){
            Object value = openRidesTable.getValueAt(selectedRow, 0);
            if (value != null){
                return Integer.parseInt(value.toString());
            }
        }
        return -1;
    }

    public int getCompletedRideId(){
        int selectedRow = completedRidesTable.getSelectedRow();
        if (selectedRow != -1){
            Object value = completedRidesTable.getValueAt(selectedRow, 0);
            if (value != null){
                return Integer.parseInt(value.toString());
            }
        }
        return -1;
    }

    // shows a JOptionPane input dialog with the choices 1-5
    // rteurns the chosen number, or -1 if cancelled
    public int askStars(){
        int stars = 0;

        // keep going until valid number is inputed
        while (stars < 1 || stars > 5){
            String input = JOptionPane.showInputDialog("How many stars? 1, 2, 3, 4, or 5?");

            // check if it was cancelled
            if (input == null){
                return -1;
            }

            try{
                stars = Integer.parseInt(input.trim());
                if (stars < 1 || stars > 5){
                    JOptionPane.showMessageDialog(null, "Please enter a number 1-5");
                }
            }
            catch (NumberFormatException e){
                JOptionPane.showMessageDialog(null, "Enter a whole number");
            }
        }
        return stars;
    }

    private void openSignUp() {
        if (signUpDialog != null && signUpDialog.isDisplayable()) {
            signUpDialog.toFront();
            return;
        }
        signUpDialog = new JDialog(loginFrame, "Driver sign-up");
        JPanel grid = new JPanel(new GridLayout(0, 2));
        grid.add(new JLabel("Name"));
        grid.add(nameField);
        grid.add(new JLabel("Zone"));
        grid.add(zoneField);
        grid.add(new JLabel("Plate"));
        grid.add(plateField);
        grid.add(new JLabel("Seats"));
        grid.add(seatsField);
        grid.add(new JLabel("Luxury"));
        grid.add(luxuryBox);
        JPanel bottom = new JPanel(new BorderLayout());
        bottom.add(signUpButton, BorderLayout.PAGE_START);
        bottom.add(signUpMessage, BorderLayout.PAGE_END);
        signUpDialog.add(grid, BorderLayout.CENTER);
        signUpDialog.add(bottom, BorderLayout.PAGE_END);
        signUpDialog.pack();
        signUpDialog.setLocationRelativeTo(loginFrame);
        signUpDialog.setVisible(true);
    }

    // messages

    // shows a message in the window the user is working in; the typed values stay
    public void showMessage(String message) {
        if (mainFrame != null) {
            mainMessage.setText(message);
        } else if (signUpDialog != null && signUpDialog.isShowing()) {
            signUpMessage.setText(message);
        } else {
            loginMessage.setText(message);
        }
    }

    // helper method that decides every selection-based button
    private void updateButtons(){
        // if the claim is allowed and the selected row is actually selected
        if (claimAllowed && openRidesTable.getSelectedRow() != -1){
            claimButton.setEnabled(true);
        }
        else{
            claimButton.setEnabled(false);
        }

        // if rating is allowed and the selected row is actually selected
        if (rateAllowed && completedRidesTable.getSelectedRow() != -1){
            rateButton.setEnabled(true);
        }
        else{
            rateButton.setEnabled(false);
        }
    }

    // main window with the ride table and the availability button
    // closes the login window and the sign-up form, opens the main window
    // only draws things and holds no protocol logic
    public void showMain(String id, String name) {
        if (signUpDialog != null) {
            signUpDialog.dispose();
        }
        loginFrame.dispose();
        
        // intitializes main frame
        mainFrame = new JFrame("Driver " + id + " - " + name);
        mainFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // the availability panel
        JPanel availability = new JPanel(new FlowLayout(FlowLayout.LEFT));
        availability.add(availabilityLabel);
        availability.add(availabilityButton);

        // the open rides and completed rides tables
        // makes sure only one row at a time can be selected
        openRidesTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        completedRidesTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        // the panel for open rides
        JPanel openPanel = new JPanel(new BorderLayout());
        openPanel.add(new JScrollPane(openRidesTable), BorderLayout.CENTER);
        openPanel.add(claimButton, BorderLayout.PAGE_END);

        // the panel for completed rides
        JPanel completedPanel = new JPanel(new BorderLayout());
        completedPanel.add(new JScrollPane(completedRidesTable), BorderLayout.CENTER);
        completedPanel.add(rateButton, BorderLayout.PAGE_END);

        // the panel for current rides
        JPanel currentPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        currentPanel.setBorder(BorderFactory.createTitledBorder("Current ride"));
        currentPanel.add(currentLabel);
        currentPanel.add(startButton);
        currentPanel.add(completeButton);

        // the panel for all rides
        JPanel ridesPanel = new JPanel(new GridLayout(0,1));
        ridesPanel.add(openPanel);
        ridesPanel.add(currentPanel);
        ridesPanel.add(completedPanel);

        mainFrame.add(availability, BorderLayout.PAGE_START);
        mainFrame.add(ridesPanel, BorderLayout.CENTER);
        mainFrame.add(mainMessage, BorderLayout.PAGE_END);
        mainFrame.setSize(800, 700);
        mainFrame.setLocationRelativeTo(null);
        mainFrame.setVisible(true);
    }

    // register listeners
    public void onToggleAvailability(ActionListener listener) {
        availabilityButton.addActionListener(listener);
    }

    public void onClaim(ActionListener listener){
        claimButton.addActionListener(listener);
    }

    public void onStart(ActionListener listener){
        startButton.addActionListener(listener);
    }

    public void onComplete(ActionListener listener){
        completeButton.addActionListener(listener);
    }

    public void onRate(ActionListener listener){
        rateButton.addActionListener(listener);
    }

    // shows only what the status says: replaces the label, the button and every row
    public void showStatus(String availability, String[] current, List<String[]> openRides, List<String[]>completed) {
        // sets availability texts
        availabilityLabel.setText(availability);
        availabilityButton.setText(availability.equals("AVAILABLE") ? "Go unavailable" : "Go available");
        
        // text for open rides
        ridesModel.setRowCount(0);
        for (String[] ride : openRides) {
            ridesModel.addRow(ride);
        }

        // text for completed rides
        completedModel.setRowCount(0);
        for (String[] ride : completed){
            completedModel.addRow(ride);
        }

        // current ride panel
        if (current == null){
            currentLabel.setText(" ");
            startButton.setEnabled(false);
            completeButton.setEnabled(false);
        }
        else{
            // set the label to the state
            currentLabel.setText(current[1].replace('_', ' ') + ": " + current[2] + ",rating of " + current[3]
            + ", pickup " + current[4] + ", destination " + current[5] + ", party of " + current[6]);
            // enabled if claimed
            startButton.setEnabled(current[1].equals("CLAIMED"));
            // enabled if in progress
            completeButton.setEnabled(current[1].equals("IN_PROGRESS"));
        }

        // can only claim is available and no current ride
        claimAllowed = availability.equals("AVAILABLE") && current == null;
        updateButtons();

        mainMessage.setText(" ");
    }

    public void showDisconnected() {
        claimAllowed = false;
        rateAllowed = false;
        claimButton.setEnabled(false);
        startButton.setEnabled(false);
        completeButton.setEnabled(false);
        rateButton.setEnabled(false);

        currentLabel.setText(" ");

        loginButton.setEnabled(false);
        openSignUpButton.setEnabled(false);
        signUpButton.setEnabled(false);
        availabilityButton.setEnabled(false);
        loginMessage.setText("Disconnected from the server");
        signUpMessage.setText("Disconnected from the server");
        mainMessage.setText("Disconnected from the server");
        if (mainFrame != null) {
            availabilityLabel.setText("DISCONNECTED");
            ridesModel.setRowCount(0);
            completedModel.setRowCount(0);
        }
    }
}
