public abstract class User{
    private String name;
    private double sum ;
    private double count;
    private static int nextId = 1;
    private int id;

    public User(String name){
        sum = 0;
        count = 0;
        this.name = name;
        id = nextId;
        nextId++;
    }

    public User(int id, String name){
        sum = 0;
        count = 0;
        this.name = name;
        this.id = id;
        if (id >= nextId){
            nextId = id + 1;
        }
    }

    public String getName(){
        return name;
    }

    // does the rating calculation and returns
    // will return 0 if the count is 0
    public double getRating(){
        if (count == 0){
            return 0;
        }
        return sum/count;
    }

    public int getId(){
        return id;
    }

    // throws unleass the stars are 1-5
    // adds to the sum and increases the count
    public void addRating(int stars) throws IllegalArgumentException{
        if (stars >= 1 && stars <= 5){
            sum += stars;
            count++;
        }
        else{
            throw new IllegalArgumentException("Stars out of the 1-5 range");
        }
    }
}