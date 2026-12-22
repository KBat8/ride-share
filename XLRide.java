public class XLRide extends Ride{
    
    public XLRide(Rider rider, String puZone, String doZone, int partySize){
        super(rider, puZone, doZone, partySize);
    }

    // returns true if driver is an available driver whose vehicle has 
    // at least 6 seats and seats the party
    // returns false otherwise
    @Override
    public boolean canBeServedBy(Driver driver){
        if (driver.getVehicle().getSeats() >= 6 && driver.getVehicle().getSeats() >= partySize){
            return true;
        }
        return false;
    }

    // $3.50 + $1.75 per mile
    @Override
    public double fare(int miles){
        return 3.50 + (1.75 * miles);
    }

    @Override
    public String type(){
        return "XL";
    }

    @Override
    public String toString(){
        String complete = "";
        if (this.isCompleted()){
            complete = " | COMPLETED";
        }
        // an open ride has no driver yet, so avoid a NullPointerException
        String driverName = "no driver yet";
        if (driver != null){
            driverName = driver.getName();
        }
        return "Ride #" + id + " (XL): " + rider.getName() + " with " + driverName + " | "
        + complete;
    }
}