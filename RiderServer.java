import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

// waits for a connection on port 5051 and hands each one to a RiderHandler on a pool of 5 threads.
public class RiderServer implements Runnable {
    private static final int PORT = 5051;
    // allow at most 5 drivers at a time
    private static final int THREADS = 5;

    private final RideShare rideShare;
    private final ConnectedDrivers connected;
    private final ConnectedRiders connectedR;
    private final ServerLog log;
    private final RideShareListener listener;

    public RiderServer(RideShare rideShare, ConnectedDrivers connected, ConnectedRiders connectedR,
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
                pool.execute(new RiderHandler(socket, rideShare, connected, connectedR, log, listener));
            }
        } catch (IOException e) {
            System.out.println("Server stopped: " + e.getMessage());
        } finally {
            pool.shutdown();
        }
    }
}
