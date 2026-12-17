package task3;

/**
 * A staff member can have up to 2 active bookings per week. It is a type of
 * User (inheritance).
 */
public class Staff extends User {

    public Staff(String id, String name) {
        // super() calls the User constructor to set the id and name
        super(id, name);
    }

    // Staff limit is 2 - this is what makes Staff different from Student
    @Override
    public int getMaxBookingsPerWeek() {
        return 2;
    }

    // Used in messages, e.g. "(the Staff limit)"
    @Override
    public String getUserType() {
        return "Staff";
    }
}
