package dayplanner;

/** An activity at school.
 * @author Muhammad Shayan ([Redacted])
 * @version 3.0
 */
public class SchoolActivity extends Activity {
    /** Creates an activity.
     * @param title non-empty title
     * @param startTime starting time
     * @param endTime ending time, strictly after the start
     * @param comment optional comment
     */
    public SchoolActivity(String title, Time startTime, Time endTime, String comment) {
        // The superclass initializes and validates the shared fields.
        super(title, startTime, endTime, comment);
    }

    /**
     * Copy constructor.
     * @param other activity to copy
     */
    public SchoolActivity(SchoolActivity other) {
        super(other);
    }

    /** @return an independent activity copy */
    @Override
    public Activity copy() {
        return new SchoolActivity(this);
    }

    @Override
    public String getType() {
        return "school";
    }
}
