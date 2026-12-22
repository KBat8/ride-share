import java.util.Objects;

public class Driver extends User{
    private String zone;
    private boolean available;
    private Vehicle vehicle;
    private Ride currRide = null;

    public Driver(String name, String zone, boolean available){
        this(name, zone, available, null);
    }

    public Driver(String name, String zone, boolean available, Vehicle vehicle){
        super(name);
        this.zone = zone;
        this.available = available;
        this.vehicle = vehicle;
    }

    // keeps its saved id
    public Driver(int id, String name, String zone, boolean available, Vehicle vehicle){
        super(id, name);
        this.zone = zone;
        this.available = available;
        this.vehicle = vehicle;
    }

    public String toString(){
        String available;
        if (isAvailable()){
            available = "AVAILABLE";
        }
        else{
            available = "UNAVAILABLE";
        }
        return "Driver #" + getId() + " " + getName() + " | zone " + zone + " | " + getRating() + " | " + available + " | " + vehicle;
    }

    public Vehicle getVehicle(){
        return vehicle;
    }

    public String getZone(){
        return zone;
    }

    public void setZone(String zone){
        this.zone = zone;
    }

    // getter and setter for the current ride
    public Ride getCurrRide(){
        return currRide;
    }

    public void setCurrRide(Ride ride){
        currRide = ride;
    }

    // returns true when currRide is not null
    // covers both claimed and in progress rides
    public boolean hasActiveRide(){
        if (currRide != null){
            return true;
        }
        return false;
    }

    public boolean isAvailable(){
        return available;
    }

    public void setAvailable(boolean available){
        this.available = available;
    }

    @Override
    public int hashCode(){
        return Objects.hash(getName(), getZone());
    }

    @Override
    public boolean equals(Object other){
        // check if this is other
        if(this == other){
            return true;
        }
        // check if other is a driver
        if (!(other instanceof Driver)){
            return false;
        }
        // downcast
        Driver otherDriver = (Driver) other;

        if (this.getName().equals(otherDriver.getName()) && this.getZone().equals(otherDriver.getZone())){
            return true;
        }
        return false;
    }
}