import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

// this is the socket to the server
public class DriverConnection implements AutoCloseable {
    private final Socket socket;
    private final BufferedReader in;
    private final PrintWriter out;

    public DriverConnection(String host, int port) throws IOException {
        socket = new Socket(host, port);
        in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
        out = new PrintWriter(socket.getOutputStream());
    }

    // writes a line
    public void send(String message) {
        out.print(message + "\n");
        out.flush();
    }

    // reads on a thread of its own, never on the EDT
    // reads a line
    public void listen(MessageListener listener) {
        Thread reader = new Thread(() -> {
            try {
                String line;
                while ((line = in.readLine()) != null) {
                    listener.messageReceived(line);
                }
            } catch (IOException e) {
                // the connection broke
                System.out.println("Connection broke " + e.getMessage());
            }
            listener.messageReceived(null); // the connection is closed
        });
        reader.setDaemon(true);
        reader.start();
    }

    // ends the connection
    @Override
    public void close() throws IOException {
        socket.close();
    }
}
