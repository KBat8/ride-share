public abstract class Ride{
    protected Driver driver;
    protected Rider rider;
    protected String pickupZone; 
    protected String dropoffZone; 
    protected int partySize;
    private static int nextId = 1;
    protected int id;
    protected RideState state;

    private static synchronized int issueId(){
        int issued = nextId;
        nextId++;
        return issued;
    }

    public Ride(Rider rider, String pickupZone, String dropoffZone, int partySize){
        if (partySize < 1){
            throw new IllegalArgumentException("Invalid party size: " + partySize);
        }
        this.rider = rider;
        this.pickupZone = pickupZone; 
        this.dropoffZone = dropoffZone; 
        this.partySize = partySize;
        this.driver = null;
        this.id = issueId();
        state = RideState.OPEN;
    }

    public abstract boolean canBeServedBy(Driver driver);

    public abstract double fare(int miles);

    public abstract String type();

    public String typeName(){
        return type();
    }

    public Driver getDriver(){
        return driver;
    }

    public Rider getRider(){
        return rider;
    }

    public int getId(){
        return id;
    }

    public int getPartySize(){
        return partySize;
    }

    public String getPickupZone(){
        return pickupZone;
    }

    public String getDropoffZone(){
        return dropoffZone;
    }

    public abstract String toString();

    // allowed only from IN_PROGRESS
    // moves to completed
    public void complete() throws IllegalStateException{
        if (state == RideState.IN_PROGRESS){
            state = RideState.COMPLETED;
        }
        else{
            throw new IllegalStateException("State: ride is not in progress");
        }
    }

    public boolean isCompleted(){
        if (state == RideState.COMPLETED){
            return true;
        }
        return false;
    }

    // getter for the state
    public RideState getState(){
        return state;
    }

    // allowed only from OPEN
    // sets the driver and moves to CLAIMED
    public void claim(Driver driver) throws IllegalStateException{
        if (state == RideState.OPEN){
            this.driver = driver;
            state = RideState.CLAIMED;
        }
        else{
            throw new IllegalStateException("State: ride is not open");
        }
    }

    // allowed only from CLAIMED
    // moves to IN_PROGRESS
    public void start() throws IllegalStateException{
        if (state == RideState.CLAIMED){
            state = RideState.IN_PROGRESS;
        }
        else{
            throw new IllegalStateException("State: ride is not claimed");
        }
    }

    // allowed only from CLAIMED
    // clears the driver and goes back to open
    // this is only for a driver who disconnects before starting
    public void reopen() throws IllegalStateException{
        if (state == RideState.CLAIMED){
            this.driver = null;
            state = RideState.OPEN;
        }
        else{
            throw new IllegalStateException("State: ride is not claimed");
        }
    }

    // ride is active if it's open, claimed, or in progress
    public boolean isActive(){
        if (state == RideState.OPEN || state == RideState.CLAIMED || state == RideState.IN_PROGRESS){
            return true;
        }
        return false;
    }
}