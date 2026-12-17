package task3;

/**
 * A sports facility that can be booked (a court or a pitch). It is abstract
 * because we never create a plain "Facility", only a Court or a Pitch.
 */
public abstract class Facility {

    // Every facility has these details
    private String id;
    private String name;
    private String location;
    private int capacity; // max number of players

    // Sets the details every facility shares - called by Court and Pitch using super()
    public Facility(String id, String name, String location, int capacity) {
        this.id = id;
        this.name = name;
        this.location = location;
        this.capacity = capacity;
    }

    // Getters - the fields are private, so other classes read them through these
    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getLocation() {
        return location;
    }

    public int getCapacity() {
        return capacity;
    }

    // Each type of facility describes its own features,
    // so Court and Pitch must write their own version of this method
    public abstract String getFeatures();

    // Gives a short text version, e.g. "Pitch 1 (P1)", if a facility is printed
    @Override
    public String toString() {
        return name + " (" + id + ")";
    }
}
