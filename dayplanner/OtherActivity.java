package dayplanner;


/** An activity outside home and school, with a required location.
 * @author Muhammad Shayan ([Redacted])
 * @version 3.0
 */
public class OtherActivity extends Activity {
    private String location;

    /** Creates an activity at another location.
     * @param title non-empty title
     * @param startTime starting time
     * @param endTime ending time, strictly after the start
     * @param comment optional comment
     * @param location non-empty location
     */
    public OtherActivity(String title, Time startTime, Time endTime,
                         String comment, String location) {
        // The superclass initializes and validates the shared fields.
        super(title, startTime, endTime, comment);
        this.location = checkedLocation(location);
    }

    /**
     * Copy constructor.
     * @param other activity to copy
     */
    public OtherActivity(OtherActivity other) {
        super(other);
        this.location = checkedLocation(other.location);
    }

    /** @return an independent activity copy */
    @Override
    public Activity copy() {
        return new OtherActivity(this);
    }

    /** Gets the location.
     * @return location
     */
    public String getLocation() {
        return location;
    }

    /** Changes the location.
     * @param location non-empty location
     * @throws IllegalArgumentException if location is null or blank
     */
    public void setLocation(String location) {
        this.location = checkedLocation(location);
    }

    /** Validates and normalizes a location before it is stored. */
    private static String checkedLocation(String location) {
        if (location == null || location.trim().isEmpty()) {
            throw new IllegalArgumentException("The location cannot be empty.");
        }
        return location.trim();
    }

    @Override
    public String getType() {
        return "other";
    }

    @Override
    public boolean equals(Object obj) {
        return super.equals(obj) && location.equals(((OtherActivity) obj).location);
    }

    @Override
    public int hashCode() {
        return super.hashCode() + location.hashCode();
    }

    @Override
    public String toString() {
        return super.toString() + " at " + location;
    }
}
