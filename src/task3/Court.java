package task3;

/**
 * A court can be indoor or outdoor. It is a type of Facility (inheritance).
 */
public class Court extends Facility {

    private boolean indoor;

    public Court(String id, String name, String location, int capacity, boolean indoor) {
        // super() calls the Facility constructor to set the shared details
        super(id, name, location, capacity);
        this.indoor = indoor;
    }

    // Overrides the Facility version, so a court describes itself in its own way
    @Override
    public String getFeatures() {
        if (indoor) {
            return "Court - Indoor";
        } else {
            return "Court - Outdoor";
        }
    }
}
