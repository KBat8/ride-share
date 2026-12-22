import java.io.PrintWriter;

// a logged-in driver + the print writer for that connection
// server knows where to send them messages
public class DriverSession {
    private final Driver driver;
    private final PrintWriter out;

    public DriverSession(Driver driver, PrintWriter out) {
        this.driver = driver;
        this.out = out;
    }

    public Driver getDriver() {
        return driver;
    }

    public PrintWriter getOut() {
        return out;
    }

    // equal when the drivers have the same id 
    // (Driver.equals compares name and zone, so it is not used)
    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof DriverSession)) {
            return false;
        }
        return driver.getId() == ((DriverSession) other).driver.getId();
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(driver.getId());
    }
}