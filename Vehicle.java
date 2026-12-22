import java.util.Objects;

public class Vehicle {
    private String plate;
    private int seats;
    private boolean luxury;

    public Vehicle(String plate, int seats, boolean luxury) {
        if (seats < 1){
            throw new IllegalArgumentException("Invalid seat count: " + seats);
        }
        // initialize the plate and seats fields
        // if supplied seats value is less than 1, then store as 1
        this.plate = plate;
        this.seats = seats;
        this.luxury = luxury;
    }

    public Vehicle(String plate, int seats){
        this(plate, seats, false);
    }

    public Vehicle(String plate) {
        // a vehicle with no seat count given has 4 seats
        this(plate, 4);
    }

    public boolean isLuxury(){
        return luxury;
    }

    public String getPlate() {
        return plate;
    }

    public int getSeats() {
        return seats;
    }

    public String toString() {
        if(luxury){
            return plate + " (" + seats + " seater, luxury)";
        }
        return plate + " (" + seats + " seater)";
    }

    @Override
    public boolean equals(Object other) {
        // check if this is other
        if(this == other){
            return true;
        }
        // check if other is a vehicle
        if (!(other instanceof Vehicle)){
            return false;
        }
        // downcast
        Vehicle otherVehicle = (Vehicle) other;

        if (this.getPlate().equals(otherVehicle.getPlate())){
            return true;
        }
        return false;
    }

    @Override
    public int hashCode(){
        return Objects.hash(getPlate());
    }
}