public class Rider extends User{

    public Rider(String name){
        super(name);
    }

    // keeps its saved id
    public Rider(int id, String name){
        super(id, name);
    }

    public String toString(){
        return "Rider #" + getId() + " " + getName();
    }
}