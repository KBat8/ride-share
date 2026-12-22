import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

// waits for a connection on port 5050 and hands each one to a DriverHandler on a pool of 5 threads.
// a 6th driver can connect, but its handler waits in the pool's queue until one of the 5 finishes

// this loops on accept() and gives each socket to a handler
public class DriverServer implements Runnable {
    private static final int PORT = 5050;
    // allow at most 5 drivers at a time
    private static final int THREADS = 5;

    private final RideShare rideShare;
    private final ConnectedDrivers connected;
    private final ConnectedRiders connectedR;
    private final ServerLog log;
    private final RideShareListener listener;

    public DriverServer(RideShare rideShare, ConnectedDrivers connected, ConnectedRiders connectedR,
    ServerLog log, RideShareListener listener) {
        this.rideShare = rideShare;
        this.connected = connected;
        this.connectedR = connectedR;
        this.log = log;
        this.listener = listener;
    }

    @Override
    public void run() {
        ExecutorService pool = Executors.newFixedThreadPool(THREADS);
        try (ServerSocket server = new ServerSocket(PORT)) {
            while (true) {
                Socket socket = server.accept();
                // talks to the server window through the listener
                pool.execute(new DriverHandler(socket, rideShare, connected, connectedR, log, listener));
            }
        } catch (IOException e) {
            System.out.println("Server stopped: " + e.getMessage());
        } finally {
            pool.shutdown();
        }
    }
}
