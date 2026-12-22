public class LuxuryRide extends Ride{

    public LuxuryRide(Rider rider, String puZone, String doZone, int partySize){
        super(rider, puZone, doZone, partySize);
    }

    // returns true if driver is an available driver whose vehicle is a luxury vehicle 
    // and seats the party
    // returns false otherwise
    @Override
    public boolean canBeServedBy(Driver driver){
        return driver.getVehicle().isLuxury()
        && driver.getVehicle().getSeats() >= partySize;
    }

    // Twice the standard fare, never less than $15.00
    @Override
    public double fare(int miles){
        double luxuryFare = 2 * (2.50 + 1.25 * miles);
        return Math.max(luxuryFare, 15.00);
    }

    @Override
    public String type(){
        return "Luxury";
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
        return "Ride #" + id + " (Luxury): " + rider.getName() + " with " + driverName + " | "
        + complete;
    }
    
}