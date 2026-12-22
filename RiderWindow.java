import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.ActionListener;
import java.util.List;
import javax.swing.JButton;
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
import javax.swing.JComboBox;

// the windows of the rider app. Every method must be called on the EDT.
public class RiderWindow {
    private final JFrame loginFrame = new JFrame("Rider login");
    private final JTextField idField = new JTextField(10);
    private final JButton loginButton = new JButton("Log in");
    private final JButton openSignUpButton = new JButton("Sign up");
    private final JLabel loginMessage = new JLabel(" ");

    private JDialog signUpDialog;
    private final JTextField nameField = new JTextField(12);
    private final JButton signUpButton = new JButton("Sign up");
    private final JLabel signUpMessage = new JLabel(" ");

    private JFrame mainFrame;
    private final JLabel mainMessage = new JLabel(" ");
    private final DefaultTableModel ridesModel = new DefaultTableModel(
            new String[] {"Ride Id", "Type", "Pickup", "Destination", "Driver", "Miles", "Fare", "State"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    private boolean rateAllowed = true;

    // the panel and parts for the current rides panel
    private final JLabel currentLabel = new JLabel(" ");
    private final JButton rateButton = new JButton("Rate");

    // ride types
    private final JComboBox<String> typeBox = new JComboBox<>(new String[] {"Standard", "XL", "Luxury"});
    // pickup
    private final JComboBox<String> pickupBox = new JComboBox<>();
    // destination
    private final JComboBox<String> dropoffBox = new JComboBox<>();
    // party size
    private final JTextField partySizeField = new JTextField(20);
    // request button
    private final JButton requestButton = new JButton("Request");

    // table for the rides
    private final JTable ridesTable = new JTable (ridesModel);

    public RiderWindow() {
        // makes the button disabled
        rateButton.setEnabled(false);

        loginFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        JPanel top = new JPanel(new FlowLayout());
        top.add(new JLabel("Rider id"));
        top.add(idField);
        JPanel buttons = new JPanel(new FlowLayout());
        buttons.add(loginButton);
        buttons.add(openSignUpButton);
        loginFrame.add(top, BorderLayout.PAGE_START);
        loginFrame.add(buttons, BorderLayout.CENTER);
        loginFrame.add(loginMessage, BorderLayout.PAGE_END);

        openSignUpButton.addActionListener(e -> openSignUp());
        ridesTable.getSelectionModel().addListSelectionListener(event -> {
            // igonre events while user is still dragging and clicking
            if (!event.getValueIsAdjusting()){
                updateButtons();
            }
        });

        loginFrame.pack();
        loginFrame.setSize(Math.max(loginFrame.getWidth(), 350), loginFrame.getHeight() + 20);
        loginFrame.setLocationRelativeTo(null);
        loginFrame.setVisible(true);
    }

    public void onLogin(ActionListener listener) {
        loginButton.addActionListener(listener);
        idField.addActionListener(listener); // Enter also logs in
    }

    public void onRate(ActionListener listener){
        rateButton.addActionListener(listener);
    }

    public void onRequest(ActionListener listener){
        requestButton.addActionListener(listener);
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

    public String getRequestType(){
        return (String) typeBox.getSelectedItem();
    }

    public String getPickup(){
        Object item = pickupBox.getSelectedItem();
        if (item == null){
            return " ";
        }
        return item.toString();
    }

    public String getDropoff(){
        Object item = dropoffBox.getSelectedItem();
        if (item == null){
            return " ";
        }
        return item.toString();
    }

    public String getPartySize(){
        return partySizeField.getText().trim();
    }

    public int getSelectedRideId(){
        int selectedRow = ridesTable.getSelectedRow();
        if (selectedRow != -1){
            Object value = ridesTable.getValueAt(selectedRow, 0);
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
        signUpDialog = new JDialog(loginFrame, "Rider sign-up");
        JPanel grid = new JPanel(new GridLayout(0, 2));
        grid.add(new JLabel("Name"));
        grid.add(nameField);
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
        int row = ridesTable.getSelectedRow();
        // enable rate button only if rate allowed
        if (row != -1 && rateAllowed && ridesTable.getValueAt(row, 7).equals("COMPLETED")){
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
        mainFrame = new JFrame("Rider " + id + " - " + name);
        mainFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // the panel for current rides
        JPanel currentPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        currentPanel.setBorder(BorderFactory.createTitledBorder("Current ride"));
        currentPanel.add(currentLabel);

        // form for requesting a ride
        JPanel fields = new JPanel(new GridLayout(0,2)); // holds the label and fields pairs
        fields.add(new JLabel("Type"));
        fields.add(typeBox);
        fields.add(new JLabel("Pickup"));
        fields.add(pickupBox);
        fields.add(new JLabel("Destination"));
        fields.add(dropoffBox);
        fields.add(new JLabel("Party size"));
        fields.add(partySizeField);

        JPanel form = new JPanel(new BorderLayout()); // puts the request button under them
        form.setBorder(BorderFactory.createTitledBorder("Request a ride"));
        form.add(fields, BorderLayout.CENTER);
        form.add(requestButton, BorderLayout.PAGE_END);

        // builds a panel for all rides
        ridesTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JPanel ridesTablePanel = new JPanel(new BorderLayout());
        ridesTablePanel.add(new JScrollPane(ridesTable), BorderLayout.CENTER);
        ridesTablePanel.add(rateButton, BorderLayout.PAGE_END);

        // the panel for all rides
        JPanel ridesPanel = new JPanel(new GridLayout(0,1));
        ridesPanel.add(currentPanel);
        ridesPanel.add(ridesTablePanel);

        mainFrame.add(form, BorderLayout.PAGE_START);
        mainFrame.add(ridesPanel, BorderLayout.CENTER);
        mainFrame.add(mainMessage, BorderLayout.PAGE_END);
        mainFrame.setSize(800, 700);
        mainFrame.setLocationRelativeTo(null);
        mainFrame.setVisible(true);
    }

    // clears both dropdowns and fills them with names
    public void setZones(List<String> zones){
        pickupBox.removeAllItems();
        for (String zone : zones){
            pickupBox.addItem(zone);
        }

        dropoffBox.removeAllItems();
        for (String zone : zones){
            dropoffBox.addItem(zone);
        }
    }

    public void showStatus(List<String[]> rides, String[] current){
        // replaces table rows with rides
        ridesModel.setRowCount(0);
        for (String[] ride : rides) {
            ridesModel.addRow(ride);
        }

        // current ride panel
        if (current == null){
            currentLabel.setText(" ");
            typeBox.setEnabled(true);
            pickupBox.setEnabled(true);
            dropoffBox.setEnabled(true);
            partySizeField.setEnabled(true);
            requestButton.setEnabled(true);
        }
        else{
            // show the state, the type, pickup and destinations zones, party size, and fare
            String text = current[2].replace('_', ' ') + ": " + current[3] + ",pickup " + current[4]
            + ", destination " + current[5] + ", party of " + current[6] + ", fare of " + current[8];

            if (!current[2].equals("OPEN")){
                currentLabel.setText(text + ",driver " + current[9] + ",rating of " + current[10] + ",plate " + current[11]);
            }
            else{
                currentLabel.setText(text);
            }
            typeBox.setEnabled(false);
            pickupBox.setEnabled(false);
            dropoffBox.setEnabled(false);
            partySizeField.setEnabled(false);
            partySizeField.setText("");
            requestButton.setEnabled(false);
        }

        updateButtons();
        mainMessage.setText(" ");
    }

    public void showDisconnected() {
        rateAllowed = false;
        rateButton.setEnabled(false);
        requestButton.setEnabled(false);
        typeBox.setEnabled(false);
        pickupBox.setEnabled(false);
        dropoffBox.setEnabled(false);
        partySizeField.setEnabled(false);

        currentLabel.setText(" ");

        loginButton.setEnabled(false);
        openSignUpButton.setEnabled(false);
        signUpButton.setEnabled(false);
        loginMessage.setText("Disconnected from the server");
        signUpMessage.setText("Disconnected from the server");
        mainMessage.setText("Disconnected from the server");
        if (mainFrame != null) {
            ridesModel.setRowCount(0);
        }
    }
}
