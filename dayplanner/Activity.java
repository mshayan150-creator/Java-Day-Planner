package dayplanner;


/**
 * Common state and behavior of all activity types. It has a title, a starting time, an ending time and an
 * optional comment. The starting time is always strictly before the ending
 * time. {@link Time} objects are copied on the way in and out so callers
 * cannot change them behind the activity's back.
 *
 * @author Muhammad Shayan ([Redacted])
 * @version 3.0
 */
public abstract class Activity {

    /**
     * Returns the activity category.
     * @return home, school or other
     */
    public abstract String getType();

    private String title;
    private Time startTime;
    private Time endTime;
    private String comment;

    /**
     * Creates the common part of an activity.
     *
     * @param title     a non-empty title
     * @param startTime the starting time, before the ending time
     * @param endTime   the ending time
     * @param comment   an optional comment; null is treated as empty
     * @throws IllegalArgumentException if the title is empty, a time is null
     *                                  or the start is not before the end
     */
    protected Activity(String title, Time startTime, Time endTime,
                      String comment) {
        // Validate first so a bad value never produces a half-built object.
        checkTimes(startTime, endTime);
        this.title = checkTitle(title);
        // Store copies so later changes to the caller's Time objects cannot
        // alter this activity.
        this.startTime = new Time(startTime);
        this.endTime = new Time(endTime);
        this.comment = (comment == null) ? "" : comment.trim(); // optional
    }

    /**
     * Copy constructor used by concrete activity copy constructors.
     *
     * @param other activity whose common fields are copied
     */
    protected Activity(Activity other) {
        this(other.title, other.startTime, other.endTime, other.comment);
    }

    /**
     * Returns an independent copy of this concrete activity.
     *
     * @return a copy with the same concrete activity type
     */
    public abstract Activity copy();

    /** Returns the trimmed title or throws if it is null or blank. */
    private static String checkTitle(String title) {
        if (title == null || title.trim().isEmpty()) {
            throw new IllegalArgumentException("The title cannot be empty.");
        }
        return title.trim();
    }

    /** Throws unless both times exist and start is strictly before end. */
    private static void checkTimes(Time start, Time end) {
        if (start == null || end == null) {
            throw new IllegalArgumentException(
                    "Both a starting and an ending time are required.");
        }
        if (!start.isBefore(end)) {
            throw new IllegalArgumentException("The starting time (" + start
                    + ") must be before the ending time (" + end + ").");
        }
    }

    /**
     * Returns the title.
     *
     * @return the title
     */
    public String getTitle() {
        return title;
    }

    /**
     * Returns a copy of the starting time.
     *
     * @return the starting time
     */
    public Time getStartTime() {
        return new Time(startTime);
    }

    /**
     * Returns a copy of the ending time.
     *
     * @return the ending time
     */
    public Time getEndTime() {
        return new Time(endTime);
    }

    /**
     * Returns the comment.
     *
     * @return the comment, empty if there is none
     */
    public String getComment() {
        return comment;
    }

    /**
     * Sets the title.
     *
     * @param title a non-empty title
     * @throws IllegalArgumentException if null or blank
     */
    public void setTitle(String title) {
        this.title = checkTitle(title);
    }

    /**
     * Sets the starting time.
     *
     * @param startTime the new start, must be before the current end
     * @throws IllegalArgumentException if null or not before the end
     */
    public void setStartTime(Time startTime) {
        setTimes(startTime, this.endTime);
    }

    /**
     * Sets the ending time.
     *
     * @param endTime the new end, must be after the current start
     * @throws IllegalArgumentException if null or not after the start
     */
    public void setEndTime(Time endTime) {
        setTimes(this.startTime, endTime);
    }

    /**
     * Sets both times at once (useful when moving the activity entirely).
     *
     * @param startTime the new start
     * @param endTime   the new end, must be after the start
     * @throws IllegalArgumentException if either is null or start is not
     *                                  before end
     */
    public void setTimes(Time startTime, Time endTime) {
        checkTimes(startTime, endTime);
        this.startTime = new Time(startTime);
        this.endTime = new Time(endTime);
    }

    /**
     * Sets the comment.
     *
     * @param comment the comment; null is stored as an empty string
     */
    public void setComment(String comment) {
        this.comment = (comment == null) ? "" : comment.trim();
    }

    /**
     * Tells whether every keyword appears as a whole word in the title.
     * Case is ignored and order does not matter, so "java programming"
     * matches "Programming in Java" but "Program" does not match
     * "Programming". Words are runs of letters and digits; punctuation
     * separates words. An empty keyword string matches everything.
     *
     * @param keywords space-separated keywords, may be null or empty
     * @return true if all keywords are in the title
     */
    public boolean matchesKeywords(String keywords) {
        // No keywords given: the user does not care, so everything matches.
        if (keywords == null || keywords.trim().isEmpty()) {
            return true;
        }

        // Every keyword must be one of the title's words (whole-word match,
        // lower-case on both sides, so case and order do not matter).
        String[] titleWords = toWords(title);
        String[] keywordList = toWords(keywords);
        for (String keyword : keywordList) {
            if (keyword.isEmpty()) {
                continue; // an empty piece (e.g. from leading punctuation)
            }
            boolean found = false;
            for (String word : titleWords) {
                if (word.equals(keyword)) {
                    found = true;
                    break;
                }
            }
            if (!found) {
                return false;
            }
        }
        return true;
    }

    /**
     * Splits text into lower-case words at every run of characters that is
     * not a letter or digit.
     */
    static String[] toWords(String text) {
        return text.toLowerCase().split("[^\\p{L}\\p{N}]+");
    }

    /**
     * Tells whether the activity lies within a time period: it starts at or
     * after {@code from} and ends at or before {@code to}. A null bound is
     * open, so (null, null) matches every activity.
     *
     * @param from the earliest allowed start, or null
     * @param to   the latest allowed end, or null
     * @return true if the activity falls within the period
     */
    public boolean isWithin(Time from, Time to) {
        // An open start (null) accepts any time; otherwise we must not start early.
        if (from != null && startTime.compareTo(from) < 0) {
            return false;
        }
        // An open end (null) accepts any time; otherwise we must not end late.
        return to == null || endTime.compareTo(to) <= 0;
    }

    /**
     * Two activities of the same concrete class are equal if their titles, times and comments are equal.
     *
     * @param obj the object to compare with
     * @return true if equal
     */
    @Override
    public boolean equals(Object obj) {
        // Same object, or different class, can be decided immediately.
        if (this == obj) {
            return true;
        }
        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }
        Activity other = (Activity) obj;
        return title.equals(other.title)
                && startTime.equals(other.startTime)
                && endTime.equals(other.endTime)
                && comment.equals(other.comment);
    }

    @Override
    public int hashCode() {
        return title.hashCode() + startTime.hashCode() + endTime.hashCode() + comment.hashCode();
    }

    /**
     * Describes the activity on one line, e.g.
     * {@code [home] Work on Java from 2026/9/10, 17:30 to 2026/9/10, 19:00 (With John Doe)}.
     *
     * @return the description
     */
    @Override
    public String toString() {
        String text = "[" + getType() + "] " + title + " from " + startTime + " to " + endTime;
        if (!comment.isEmpty()) {
            text += " (" + comment + ")";
        }
        return text;
    }
}
