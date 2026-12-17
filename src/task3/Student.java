package task3;

/**
 * A student can have up to 3 active bookings per week. It is a type of User
 * (inheritance).
 */
public class Student extends User {

    public Student(String id, String name) {
        // super() calls the User constructor to set the id and name
        super(id, name);
    }

    // Student limit is 3 - this is what makes Student different from Staff
    @Override
    public int getMaxBookingsPerWeek() {
        return 3;
    }

    // Used in messages, e.g. "(the Student limit)"
    @Override
    public String getUserType() {
        return "Student";
    }
}
