public class StandardRide extends Ride{
    
    public StandardRide(Rider rider, String puZone, String doZone, int partySize){
        super(rider, puZone, doZone, partySize);
    }

    // returns true is driver is an available driver whose vehicle seats the party
    // false otherwise 
    @Override
    public boolean canBeServedBy(Driver driver){
        if(driver.getVehicle().getSeats() >= partySize){
            return true;
        }
        return false;
    }

    // $2.50 + $1.25 per mile of travel
    @Override
    public double fare(int miles){
        return 2.50 + (1.25 * miles);
    }

    @Override
    public String type(){
        return "Standard";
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
        return "Ride #" + id + " (Standard): " + rider.getName() + " with " + driverName + " | "
        + complete;
    }
}