import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

// loads drivers (id, name, zone, plate, seats, luxury) and riders (id, name)
// bad lines give the file name and line number
public class RideShareReader {

    // reads the driver and rider file, then adds each user tot he ride share
    public static void load(RideShare rideShare, Path driverFile, Path riderFile) throws IOException {
        loadDrivers(rideShare, driverFile);
        loadRiders(rideShare, riderFile);
    }

    private static void loadDrivers(RideShare rideShare, Path file) throws IOException {
        List<String> lines = Files.readAllLines(file);
        for (int i = 0; i < lines.size(); i++) {
            String line = lines.get(i);
            if (line.isBlank()) {
                continue;
            }
            try {
                String[] parts = split(line, 6);
                int id = Integer.parseInt(parts[0]);
                int seats = Integer.parseInt(parts[4]);
                boolean luxury = parseBoolean(parts[5]);
                rideShare.addDriver(id, parts[1], parts[2], parts[3], seats, luxury);
            } catch (IllegalArgumentException e) {   
                throw new IllegalArgumentException(file.getFileName() + ", line " + (i + 1));
            }
        }
    }

    private static void loadRiders(RideShare rideShare, Path file) throws IOException {
        List<String> lines = Files.readAllLines(file);
        for (int i = 0; i < lines.size(); i++) {
            String line = lines.get(i);
            if (line.isBlank()) {
                continue;
            }
            try {
                String[] parts = split(line, 2);
                int id = Integer.parseInt(parts[0]);
                rideShare.addRider(id, parts[1]);
            } catch (IllegalArgumentException e) {
                throw new IllegalArgumentException(file.getFileName() + ", line " + (i + 1));
            }
        }
    }

    // splits on commas
    // trims each part
    // and requires exactly the ount number of parts
    private static String[] split(String line, int count) {
        String[] parts = line.split(",", -1);
        if (parts.length != count) {
            throw new IllegalArgumentException("Wrong number of parts");
        }
        for (int j = 0; j < parts.length; j++) {
            parts[j] = parts[j].trim();
            if (parts[j].isEmpty()) {
                throw new IllegalArgumentException("Empty part");
            }
        }
        return parts;
    }

    private static boolean parseBoolean(String text) {
        if (text.equals("true")) {
            return true;
        }
        if (text.equals("false")) {
            return false;
        }
        throw new IllegalArgumentException("Not true or false: " + text);
    }
}