import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

// one log file shared by every thread of the server
// writes lines to server.log, each line has the time and an event
// synchronized, so many threads can write without mixing lines up
public class ServerLog {
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm:ss");
    private final PrintWriter out;

    public ServerLog(String fileName) throws IOException {
        out = new PrintWriter(new FileWriter(fileName, true)); // append
    }

    // appends "HH:mm:ss event" and flushes right away
    // synchronized because threads share it
    public synchronized void write(String event) {
        out.println(LocalTime.now().format(TIME) + " " + event);
        out.flush();
    }
}