import java.io.PrintWriter;

// a logged-in rider together with the PrintWriter of the rider's connection
// server knows where to send them messages
public class RiderSession {
    private final Rider rider;
    private final PrintWriter out;

    public RiderSession(Rider rider, PrintWriter out) {
        this.rider = rider;
        this.out = out;
    }

    public Rider getRider() {
        return rider;
    }

    public PrintWriter getOut() {
        return out;
    }

    // compares riders by id
    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof RiderSession)) {
            return false;
        }
        return rider.getId() == ((RiderSession) other).rider.getId();
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(rider.getId());
    }
}