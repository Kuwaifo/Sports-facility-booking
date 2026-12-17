package task3;

/**
 * A user who can book facilities. 
 * It is abstract because every user is either a Student or Staff.
 */
public abstract class User {

    // Every user has an id and a name
    private String id;
    private String name;

    // Sets the id and name - called by Student and Staff using super()
    public User(String id, String name) {
        this.id = id;
        this.name = name;
    }

    // Getters - the fields are private, so other classes read them through these
    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    // Students and staff have different booking limits per week,
    // so each subclass gives its own number
    public abstract int getMaxBookingsPerWeek();

    // Returns "Student" or "Staff" - used when printing
    public abstract String getUserType();

    // Gives a short text version, e.g. "Amy Jones (Student)", if a user is printed
    @Override
    public String toString() {
        return name + " (" + getUserType() + ")";
    }
}
