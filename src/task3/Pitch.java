package task3;

/**
 * A pitch is outdoor and may or may not have floodlights. It is a type of
 * Facility (inheritance).
 */
public class Pitch extends Facility {

    private boolean floodlight;

    public Pitch(String id, String name, String location, int capacity, boolean floodlight) {
        // super() calls the Facility constructor to set the shared details
        super(id, name, location, capacity);
        this.floodlight = floodlight;
    }

    // Overrides the Facility version, so a pitch describes itself in its own way
    @Override
    public String getFeatures() {
        if (floodlight) {
            return "Pitch - Outdoor, with floodlights";
        } else {
            return "Pitch - Outdoor, no floodlights";
        }
    }
}
