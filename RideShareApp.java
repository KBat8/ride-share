import java.io.IOException;
import java.nio.file.Path;
import javax.swing.SwingUtilities;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

// opens the log
// starts the served on its own thread
// after a successful request, it refreshes the window and sends everyone their new status
public class RideShareApp implements RideShareListener{
    private RideShare rideShare;
    private MainWindow window;
    private ConnectedDrivers connected;
    private ConnectedRiders connectedR;

    public static void main(String[] args){
        // check that there's one argument for zones or three for zones, drivers, and riders
        if(args.length != 1 && args.length != 3){
            System.out.println("Usage: java RideShareApp <zones.csv> [<drivers.csv> <riders.csv>]");
            System.exit(1);
        }

        // load the graph
        Graph graph;
        try{
            // we gotta go to args at 0 since that's where the file starts
            graph = GraphLoader.load(Path.of(args[0]));
        }
        // if the file can't be read
        catch (IOException e){
            System.out.println("Could not read file: " + e);
            return;
        }
        // if the file has a bad line
        catch (IllegalArgumentException e){
            System.out.println("Bad zone file: " + e.getMessage());
            return;
        }

        // but if we can successfully load the graph, create a RideShare
        RideShare rideShare = new RideShare(graph);

        if(args.length == 3){
            try{
                RideShareReader.load(rideShare, Path.of(args[1]), Path.of(args[2]));
            }
            catch(IOException e){
                System.out.println("Could not read file: " + e);
            }
            catch(IllegalArgumentException e){
                System.out.println("Bad user file: " + e.getMessage());
                System.exit(1);
            }
        }

        // open the log before the window
        ServerLog log;
        try{
            log = new ServerLog("server.log");
        }
        catch (IOException e){
            System.out.println("Could not open log: " + e);
            System.exit(1);
            return;
        }

        // one ConnectedDrivers for the whole server
        ConnectedDrivers connected = new ConnectedDrivers(rideShare);
        ConnectedRiders connectedR = new ConnectedRiders(rideShare);

        // open the window
        SwingUtilities.invokeLater(() -> new RideShareApp(rideShare, connected, connectedR, log));
    }

    public RideShareApp(RideShare rideShare, ConnectedDrivers connected, ConnectedRiders connectedR, ServerLog log){
        this.rideShare = rideShare;
        this.connected = connected;
        this.connectedR = connectedR;
        window = new MainWindow(rideShare);

        window.onSignUpRider(e -> signUpRider());
        window.onSignUpDriver(e -> signUpDriver());
        window.onSave(e -> save());

        window.showRideShare(rideShare);

        // run the server on a thread of its own (accept() blocks)
        new Thread(new DriverServer(rideShare, connected, connectedR, log, this)).start();
        new Thread(new RiderServer(rideShare, connected, connectedR, log, this)).start();
    }

    // called from a thread of the server's pool, not the EDT
    @Override
    public void rideShareChanged(){
        SwingUtilities.invokeLater(() -> window.showRideShare(rideShare));
    }

    // throws exceptions when a comma is in the name
    private void signUpRider(){
        try{
            rideShare.signUpRider(window.getRiderFormName());
        }
        catch(IllegalArgumentException e){
            window.showError(e.getMessage());
            return;
        }

        window.clearRiderForm();
        window.showRideShare(rideShare);
    }

    // do the same with driver
    private void signUpDriver(){
        int seats;

        try{
            seats = Integer.parseInt(window.getDriverFormSeats().trim());
        }
        catch (NumberFormatException e){
            window.showError("Invalid seat count: " + window.getDriverFormSeats());
            return;
        }
        try{
            rideShare.signUpDriver(window.getDriverFormName(), window.getDriverFormZone(),
                    window.getDriverFormPlate(), seats, window.isDriverFormLuxuryChecked());
        }
        catch (IllegalArgumentException e){
            window.showError(e.getMessage());
            return;
        }

        window.clearDriverForm();
        window.showRideShare(rideShare);
    }

    // runs whe the save button is clicked
    private void save(){
        // build the lines
        List<String> driverLines = RideShareWriter.driverLines(rideShare.allDrivers());
        List<String> riderLines = RideShareWriter.riderLines(rideShare.allRiders());

        window.setSaveEnabled(false);
        window.showSaveStatus("Saving...");

        ExecutorService pool = Executors.newFixedThreadPool(2);
        Future<Integer> driverFuture = RideShareWriter.write(pool, Path.of("driver.csv"), driverLines);
        Future<Integer> riderFuture = RideShareWriter.write(pool, Path.of("rider.csv"), riderLines);

        // wait for both
        Thread waiter = new Thread(() -> {
            int driversSaved = 0;
            int ridersSaved = 0;
            boolean driverFailed = false;
            boolean riderFailed = false;

            try{
                driversSaved = driverFuture.get();
            }
            catch (ExecutionException e){
                driverFailed = true;
            }
            catch (InterruptedException e){
                pool.shutdownNow();
                return;
            }

            try{
                ridersSaved = riderFuture.get();
            }
            catch (ExecutionException e){
                riderFailed = true;
            }
            catch (InterruptedException e){
                pool.shutdownNow();
                return;
            }

            pool.close();

            // pick the status message
            String status;
            if (driverFailed && riderFailed){
                status = "Could not save: driver.csv, rider.csv";
            }
            else if (driverFailed){
                status = "Could not save: driver.csv";
            }
            else if (riderFailed){
                status = "Could not save: rider.csv";
            }
            else{
                status = "Saved drivers: " + driversSaved + ", riders: " + ridersSaved;
            }

            // make sure to finish on the EDT
            String message = status;
            SwingUtilities.invokeLater(() -> {
                window.showSaveStatus(message);
                window.setSaveEnabled(true);
            });
        });
        waiter.start();
    }
}