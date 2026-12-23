package dayplanner;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Scanner;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.FileNotFoundException;
import java.io.PrintWriter;

/**
 * Stores, searches, loads and saves activities using one list and a title index.
 * @author Muhammad Shayan ([Redacted])
 * @version 3.0
 */
public class DayPlanner {
    // Store all three activity types together using their superclass.
    private ArrayList<Activity> activities = new ArrayList<Activity>();
    // Each title word maps to the positions of activities containing it.
    private HashMap<String, ArrayList<Integer>> titleIndex =
            new HashMap<String, ArrayList<Integer>>();

    /** Creates an empty planner. */
    public DayPlanner() {
    }

    /** Adds an activity and updates the title index.
     * @param activity activity to add
     */
    public void addActivity(Activity activity) {
        if (activity == null) {
            throw new IllegalArgumentException("Activity cannot be null.");
        }
        Activity storedActivity = activity.copy();
        // The new activity goes at the next unused list position.
        int position = activities.size();
        activities.add(storedActivity);
        String[] words = Activity.toWords(storedActivity.getTitle());
        for (String word : words) {
            if (!word.isEmpty()) {
                if (!titleIndex.containsKey(word)) {
                    titleIndex.put(word, new ArrayList<Integer>());
                }
                ArrayList<Integer> positions = titleIndex.get(word);
                // A repeated word in one title should index that activity only once.
                if (!positions.contains(position)) {
                    positions.add(position);
                }
            }
        }
    }

    /** Finds activities matching all supplied search conditions.
     * @param type activity type, or empty for all types
     * @param keywords title keywords, or empty for any title
     * @param from earliest starting time, or null
     * @param to latest ending time, or null
     * @return matching activities in list order
     */
    public ArrayList<Activity> search(String type, String keywords, Time from, Time to) {
        return search(type, keywords, from, to, "", "");
    }

    /** Finds activities with the base criteria and optional comment/location text.
     * @param type activity type, or empty for all types
     * @param keywords title keywords, or empty for any title
     * @param from earliest starting time, or null
     * @param to latest ending time, or null
     * @param comment comment text to find, or empty
     * @param location location text to find, or empty
     * @return matching activities in list order
     */
    public ArrayList<Activity> search(String type, String keywords, Time from, Time to,
                                      String comment, String location) {
        type = (type == null) ? "" : type.trim().toLowerCase();
        keywords = (keywords == null) ? "" : keywords;
        comment = (comment == null) ? "" : comment.trim().toLowerCase();
        location = (location == null) ? "" : location.trim().toLowerCase();
        if (!type.isEmpty() && !type.equals("home") && !type.equals("school")
                && !type.equals("other")) {
            throw new IllegalArgumentException("Type must be home, school, other, or empty.");
        }
        if (from != null && to != null && from.compareTo(to) >= 0) {
            throw new IllegalArgumentException("Search start time must be before end time.");
        }
        ArrayList<Integer> candidates = new ArrayList<Integer>();
        boolean firstWord = true;
        for (String word : Activity.toWords(keywords)) {
            if (word.isEmpty()) {
                continue;
            }
            if (!titleIndex.containsKey(word)) {
                return new ArrayList<Activity>();
            }
            ArrayList<Integer> positions = titleIndex.get(word);
            if (firstWord) {
                // Copy the first list so later intersections do not change the index.
                for (Integer position : positions) {
                    candidates.add(position);
                }
                firstWord = false;
            } else {
                // Keep only positions that also contain the next keyword.
                ArrayList<Integer> intersection = new ArrayList<Integer>();
                for (Integer position : candidates) {
                    if (positions.contains(position)) {
                        intersection.add(position);
                    }
                }
                candidates = intersection;
            }
        }
        // With no keywords, check every activity sequentially.
        if (firstWord) {
            for (int i = 0; i < activities.size(); i++) {
                candidates.add(i);
            }
        }
        ArrayList<Activity> matches = new ArrayList<Activity>();
        // Apply the remaining conditions to the keyword candidates.
        for (Integer position : candidates) {
            Activity activity = activities.get(position);
            if ((type.isEmpty() || type.equals(activity.getType()))
                    && activity.isWithin(from, to)
                    && (comment.isEmpty() || activity.getComment().toLowerCase().contains(comment))
                    && locationMatches(activity, location)) {
                matches.add(activity.copy());
            }
        }
        return matches;
    }

    private boolean locationMatches(Activity activity, String location) {
        if (location.isEmpty()) {
            return true;
        }
        return activity instanceof OtherActivity
                && ((OtherActivity) activity).getLocation().toLowerCase().contains(location);
    }

    /** Creates the appropriate subclass. */
    private Activity createActivity(String type, String title, Time start, Time end,
                                    String comment, String location) {
        if (type.equals("home")) {
            return new HomeActivity(title, start, end, comment);
        } else if (type.equals("school")) {
            return new SchoolActivity(title, start, end, comment);
        } else if (type.equals("other")) {
            return new OtherActivity(title, start, end, comment, location);
        }
        throw new IllegalArgumentException("Invalid activity type.");
    }

    /** Loads the file and indexes each activity as it is added.
     * @param filename input filename
     * @throws FileNotFoundException if an existing file cannot be opened
     * @throws IllegalArgumentException if a record is invalid
     */
    public void load(String filename) throws FileNotFoundException {
        File file = new File(filename);
        // On the first run there may be no file to load.
        if (!file.exists()) {
            return;
        }
        Scanner input = new Scanner(new FileInputStream(filename));
        String type = null;
        String title = null;
        String start = null;
        String end = null;
        String comment = "";
        String location = null;
        try {
            while (input.hasNextLine()) {
                String line = input.nextLine().trim();
                if (line.isEmpty()) {
                    continue;
                }
                // Separate the field name from its quoted value.
                int separator = line.indexOf('=');
                if (separator < 1) {
                    throw new IllegalArgumentException("Expected key = \"value\".");
                }
                String key = line.substring(0, separator).trim().toLowerCase();
                String value = line.substring(separator + 1).trim();
                if (value.length() < 2 || !((value.startsWith("\"") && value.endsWith("\""))
                        || (value.startsWith("\u201c") && value.endsWith("\u201d")))) {
                    throw new IllegalArgumentException("File values must be quoted.");
                }
                value = value.substring(1, value.length() - 1);
                if (key.equals("type")) {
                    // A new type marks the next record; store the previous one first.
                    if (type != null) {
                        addActivity(createActivity(type, title, Time.parse(start),
                                Time.parse(end), comment, location));
                    }
                    // Clear the old fields before reading the new activity.
                    type = value.toLowerCase();
                    title = null;
                    start = null;
                    end = null;
                    comment = "";
                    location = null;
                } else if (type == null) {
                    throw new IllegalArgumentException("Each record must start with type.");
                } else if (key.equals("title")) {
                    title = value;
                } else if (key.equals("start")) {
                    start = value;
                } else if (key.equals("end")) {
                    end = value;
                } else if (key.equals("comment")) {
                    comment = value;
                } else if (key.equals("location")) {
                    location = value;
                } else {
                    throw new IllegalArgumentException("Unknown field: " + key);
                }
            }
            // The last record has no following type line to trigger its addition.
            if (type != null) {
                addActivity(createActivity(type, title, Time.parse(start),
                        Time.parse(end), comment, location));
            }
        } finally {
            input.close();
        }
    }

    /** Saves all activities in the same format used for input.
     * @param filename output filename
     * @throws FileNotFoundException if the output file cannot be opened
     */
    public void save(String filename) throws FileNotFoundException {
        // Replace the file with the complete list, including loaded activities.
        PrintWriter output = new PrintWriter(new FileOutputStream(filename));
        for (Activity activity : activities) {
            output.println("type = \"" + activity.getType() + "\"");
            output.println("title = \"" + activity.getTitle() + "\"");
            output.println("start = \"" + activity.getStartTime() + "\"");
            output.println("end = \"" + activity.getEndTime() + "\"");
            output.println("comment = \"" + activity.getComment() + "\"");
            // Only OtherActivity has the additional location field.
            if (activity instanceof OtherActivity) {
                output.println("location = \"" + ((OtherActivity) activity).getLocation() + "\"");
            }
            output.println();
        }
        // Closing the stream flushes the buffered output to the file.
        output.close();
    }

    /**
     * Starts the Swing interface; the optional first argument selects its data file.
     * @param args optional data-file path
     */
    public static void main(String[] args) {
        String filename = (args.length > 0 && !args[0].trim().isEmpty())
                ? args[0] : "activities.txt";
        javax.swing.SwingUtilities.invokeLater(() -> new DayPlannerGUI(filename).show());
    }
}
