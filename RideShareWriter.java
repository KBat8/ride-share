import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;

// turns users into the same csv lines and writes them with a callable
public class RideShareWriter {

    // makes sure that there's one line per driver
    public static List<String> driverLines(List<Driver> drivers) {
        List<String> lines = new ArrayList<String>();
        for (Driver driver : drivers) {
            Vehicle vehicle = driver.getVehicle();
            lines.add(driver.getId() + "," + driver.getName() + "," + driver.getZone() + "," + vehicle.getPlate() + "," + vehicle.getSeats() + "," + vehicle.isLuxury());
        }
        return lines;
    }

    // makes sure there's one line per rider
    public static List<String> riderLines(List<Rider> riders) {
        List<String> lines = new ArrayList<String>();
        for (Rider rider : riders) {
            lines.add(rider.getId() + "," + rider.getName());
        }
        return lines;
    }

    public static Future<Integer> write(ExecutorService pool, Path file, List<String> lines) {
        Callable<Integer> task = () -> {
            Files.write(file, lines); 
            return lines.size();
        };
        return pool.submit(task);
    }
}