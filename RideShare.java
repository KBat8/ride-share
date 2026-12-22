import java.util.List;
import java.util.ArrayList;

// the center of the server
// does the tasks and computations needed for the program
public class RideShare {
    private List<Driver> drivers = new ArrayList<>();
    private List<Rider> riders = new ArrayList<>();
    private List<Ride> rides = new ArrayList<>();

    private Graph graph; 

    public RideShare(Graph graph){ 
        this.graph = graph;
    }

    public Graph getGraph(){ 
        return graph;
    }

    // validate and create
    public synchronized Driver signUpDriver(String name, String zone, String plate, int seats, boolean luxury) {
        if (!graph.hasZone(zone)){
            throw new IllegalArgumentException("Invalid zone: " + zone);
        }

        checkNoComma(name, "Invalid name: ");
        checkNoComma(plate, "Invalid plate: ");

        Vehicle vehicle = new Vehicle(plate, seats, luxury);
        Driver driver = new Driver(name, zone, true, vehicle);
        drivers.add(driver);

        return driver;
    }

    // validate and create
    public synchronized Rider signUpRider(String name) {
        checkNoComma(name, "Invalid name: ");
        Rider rider = new Rider(name);
        riders.add(rider);

        return rider;
    }

    // throws and illegal argument exception if the given string contains a comma
    private static void checkNoComma(String str, String message){
        if (str.contains(",")){
            throw new IllegalArgumentException(message + str);
        }
    }

    // returns true if a driver or a rider already has the id, and false otherwise.
    private boolean hasId(int id){
        // checks for a driver having the id
        for (int i = 0; i < drivers.size(); i++){
            if (drivers.get(i).getId() == id){
                return true;
            }
        }

        // checks for a rider having the id
        for (int i = 0; i < riders.size(); i++){
            if (riders.get(i).getId() == id){
                return true;
            }
        }

        return false;
    }

    // adds a driver with the given id
    public synchronized Driver addDriver(int id, String name, String zone, String plate, int seats, boolean luxury){
        if (!graph.hasZone(zone)){
            throw new IllegalArgumentException("Invalid zone: " + zone);
        }

        // check for commas
        checkNoComma(name, "Invalid name: ");
        checkNoComma(plate, "Invalid plate: ");
        
        // check that the id isn't already used
        if (hasId(id)){
            throw new IllegalArgumentException("Duplicate id: " + id);
        }

        Vehicle vehicle = new Vehicle(plate, seats, luxury);
        Driver driver = new Driver(id, name, zone, true, vehicle);
        drivers.add(driver);

        return driver;
    }

    // adds a rider with the given id
    public synchronized Rider addRider(int id, String name){
        checkNoComma(name, "Invalid name: ");
        if(hasId(id)){
            throw new IllegalArgumentException("Duplicate id: " +id);
        }

        Rider rider = new Rider(id, name);
        riders.add(rider);

        return rider;
    }

    // returns a new list holding every driver followed by every rider
    public synchronized List<User> allUsers() { 
        List<User> users = new ArrayList<>(); 
        users.addAll(drivers);
        users.addAll(riders);

        return users;
    }

    // returns a new list holding each driver's vehicle in sign-up order
    public synchronized List<Vehicle> allVehicles(){ 
        List<Vehicle> vehicles = new ArrayList<>(); 
        for (int i = 0; i < drivers.size(); i++){
            vehicles.add(drivers.get(i).getVehicle());
        }

        return vehicles;
    }

    // returns teh drivers in sign-up order.
    public synchronized List<Driver> allDrivers(){
        List<Driver> result = new ArrayList<>();
        result.addAll(drivers);
        return result;
    }

    // returns the riders in sign-up order.
    public synchronized List<Rider> allRiders(){
        List<Rider> result = new ArrayList<>();
        result.addAll(riders);
        return result;
    }

    public synchronized Driver findDriver(int id) throws UserNotFoundException{
        for (int i = 0; i < drivers.size(); i++){
            if (drivers.get(i).getId() == id){
                return drivers.get(i);
            }
        }
        throw new UserNotFoundException("No driver with id " + id);
    }

    public synchronized Rider findRider(int id) throws UserNotFoundException{
        for (int i = 0; i < riders.size(); i++){
            if (riders.get(i).getId() == id){
                return riders.get(i);
            }
        }
        throw new UserNotFoundException("No rider with id " + id);
    }

    private Ride findRide(int rideId){
        for (int i = 0; i < rides.size(); i++) {
            if (rides.get(i).getId() == rideId) {
                return rides.get(i);
            }
        }
        throw new IllegalArgumentException("No ride with id " + rideId);
    }

    // returns a new list of every available driver in sign-up order
    public synchronized List<Driver> availableDrivers(){ 
        List<Driver> result = new ArrayList<>(); 
        for (int i = 0; i < drivers.size(); i++){
            if (drivers.get(i).isAvailable()){
                result.add(drivers.get(i));
            }
        }
        return result;
    }

    // returns the ride's fare from the shortest distance between its zones.
    public synchronized double fare(Ride ride){
        int miles = graph.shortestDistance(ride.getPickupZone(), ride.getDropoffZone());
        return ride.fare(miles);
    }

    // Creates an open ride; no driver is assigned.
    // Checks run in this order: rider, active ride, zones and route, type, party size. 
    // A rejected request uses no ride id.
    public synchronized Ride request(int riderId, String type, String pickup, String dropoff, int partySize)
            throws UserNotFoundException {
        Rider rider = findRider(riderId);
        // checks if the rider has any ride where isActive() is true
        // loop through the rides
        for (Ride ride: rides){
            if (ride.getRider() == rider && ride.isActive()){
                throw new IllegalArgumentException("Rider has an active ride");
            }
        }
        graph.shortestDistance(pickup, dropoff); // throws "Invalid zone: ..." or "No route from ..."

        if (!type.equals("Standard") && !type.equals("XL") && !type.equals("Luxury")){
            throw new IllegalArgumentException("Invalid ride type: " + type);
        }
        if (partySize < 1){
            throw new IllegalArgumentException("Invalid party size: " + partySize);
        }

        Ride ride;
        if (type.equals("Standard")){
            ride = new StandardRide(rider, pickup, dropoff, partySize);
        }
        else if (type.equals("XL")){
            ride = new XLRide(rider, pickup, dropoff, partySize);
        }
        else{
            ride = new LuxuryRide(rider, pickup, dropoff, partySize);
        }
        rides.add(ride);
        return ride;
    }

    // open rides that the driver can serve, oldest first
    public synchronized List<Ride> openRidesFor(Driver driver){
        List<Ride> result = new ArrayList<>();

        // if the driver is unavailable or has a current ride
        if (driver.isAvailable() == false || driver.getCurrRide() != null){
            // return an empty list
            return result;
        }
        // otherwise return the open rides the driver can serve
        for (Ride ride : rides){
            if (ride.getState() == RideState.OPEN && ride.canBeServedBy(driver)){
                result.add(ride);
            }
        }
        return result;
    }

    // completed rides that the driver has done
    // has the newest first
    public synchronized List<Ride> completedRidesFor(Driver driver){
        List<Ride> result = new ArrayList<>();

        for (Ride ride : rides){
            if (ride.getDriver() == driver && ride.isCompleted()){
                result.add(ride);
            }
        }
        List<Ride> reversed = result.reversed();
        return reversed;
    }

    // the rides taken by the rider
    // has the newest be first
    public synchronized List<Ride> ridesOf(Rider rider){
        List<Ride> result = new ArrayList<>();

        for (Ride ride : rides){
            if (ride.getRider() == rider){
                result.add(ride);
            }
        }
        List<Ride> reversed = result.reversed();
        return reversed;
    }

    // computes the miles from the pickup zone to the dropoff zone
    public synchronized int miles(Ride ride){
        return graph.shortestDistance(ride.getPickupZone(), ride.getDropoffZone());
    }

    // computes the miles from the driver's zone to the pickup zone
    // plus the pickup to dropoff miles (so total miles)
    public synchronized int milesFor(Driver driver, Ride ride){
        return graph.shortestDistance(driver.getZone(), ride.getPickupZone()) + miles(ride);
    }

    public synchronized void setAvailable(Driver driver, boolean available){
        driver.setAvailable(available);
    }

    public synchronized List<Ride> allRides(){
        List<Ride> result = new ArrayList<>();
        result.addAll(rides);
        return result;
    }

    // completes a ride the given driver is on
    // change the ride's state and the driver's zone
    public synchronized void complete(Driver driver){
        // the driver's current ride
        Ride ride = driver.getCurrRide();
        // if the driver's current ride is null or not in progress
        if (ride == null || ride.getState() != RideState.IN_PROGRESS){
            throw new IllegalArgumentException("No ride in progress");
        }
        ride.complete();
        // move the driver to the destination
        driver.setZone(ride.getDropoffZone());
        driver.setCurrRide(null);
    }

    // makes a lot of checks and then assigns a driver to a ride
    // change ride's state and driver's zone
    public synchronized void claim(Driver driver, int rideId){
        // checks if the driver has a current ride
        if (driver.getCurrRide() != null){
            throw new IllegalArgumentException("Driver has an active ride");
        }
        // the driver is unavailable
        if (!driver.isAvailable()){
            throw new IllegalArgumentException("Driver is unavailable");
        }
        // no ride has the id
        int rId = 0;
        for (Ride ride: rides){
            if (ride.getId() == rideId){
                rId = rideId;
            }
        }
        if (rId == 0){
            throw new IllegalArgumentException("No ride with id " + rideId);
        }

        // ride with the id
        Ride r = findRide(rideId);
        // the ride is not open
        if (r.getState() != RideState.OPEN){
            throw new IllegalArgumentException("Ride " + rideId + " is not open");
        }

        // and canBeServedBy is false
        if (!r.canBeServedBy(driver)){
            throw new IllegalArgumentException("Driver cannot serve ride " + rideId);
        }

        // passes all the checks
        r.claim(driver);
        driver.setCurrRide(r);
    }

    // if the driver's current ride is null or not claimed, throws an excpeption
    // otherwise use the ride's start and move the driver to the pickup zone
    public synchronized void start(Driver driver){
        Ride ride = driver.getCurrRide();
        if (ride == null || ride.getState() != RideState.CLAIMED){
            throw new IllegalArgumentException("No claimed ride");
        }
        ride.start();
        driver.setZone(ride.getPickupZone());
    }

    // rates the rider
    public synchronized void rateRider(Driver driver, int rideId, int stars){
        // check that the stars are in th evalid 1-5 range
        if (stars < 1 || stars > 5){
            throw new IllegalArgumentException("Invalid rating: " + stars);
        }

        // checks that the id is theirs
        if (findRide(rideId).getDriver() != driver){
            throw new IllegalArgumentException("Ride " + rideId + " is not yours");
        }

        // checks the ride is completed
        if (findRide(rideId).getState() != RideState.COMPLETED){
            throw new IllegalArgumentException("Ride " + rideId + " is not completed");
        }

        findRide(rideId).getRider().addRating(stars);
    }

    // rates the driver
    public synchronized void rateDriver(Rider rider, int rideId, int stars){
        // check that the stars are in th evalid 1-5 range
        if (stars < 1 || stars > 5){
            throw new IllegalArgumentException("Invalid rating: " + stars);
        }

        // checks that the id is theirs
        if (findRide(rideId).getRider() != rider){
            throw new IllegalArgumentException("Ride " + rideId + " is not yours");
        }

        // checks the ride is completed
        if (findRide(rideId).getState() != RideState.COMPLETED){
            throw new IllegalArgumentException("Ride " + rideId + " is not completed");
        }

        findRide(rideId).getDriver().addRating(stars);
    }

    // driver becomes unavailable
    // claimed ride goes back to open
    // ride in progress is cmpleted
    public synchronized void disconnectDriver(Driver driver){
        driver.setAvailable(false);

        Ride ride = driver.getCurrRide();
        if (ride == null){
            return; 
        }

        // if the driver's ride is claimed
        if (ride.getState() == RideState.CLAIMED){
            ride.reopen();
            driver.setCurrRide(null);
        }

        // if the driver's ride is in progress
        if (ride.getState() == RideState.IN_PROGRESS){
            complete(driver);
        }
    }
}