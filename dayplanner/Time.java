package dayplanner;


/**
 * A point in time with minute precision: year, month, day, hour and minute.
 * <p>
 * Every instance is always valid. The year must be a positive integer, the
 * month 1-12, the day between 1 and the number of days in that month (leap
 * years are handled), the hour 0-23 and the minute 0-59. Invalid values cause
 * an {@link IllegalArgumentException}.
 * <p>
 * This class was written from scratch; no code from the textbook's Date
 * classes or the Java API was re-used.
 *
 * @author Muhammad Shayan ([Redacted])
 * @version 3.0
 */
@SuppressWarnings("rawtypes")
public class Time implements Comparable {

    /** Number of days in each month of a non-leap year (index 0 = January). */
    private static final int[] DAYS_IN_MONTH =
            {31, 28, 31, 30, 31, 30, 31, 31, 30, 31, 30, 31};

    private int year;
    private int month;
    private int day;
    private int hour;
    private int minute;

    /**
     * Creates a time from its five components.
     *
     * @param year   year, at least 1
     * @param month  month, 1-12
     * @param day    day of month, valid for the given month and year
     * @param hour   hour, 0-23
     * @param minute minute, 0-59
     * @throws IllegalArgumentException if any component is out of range
     */
    public Time(int year, int month, int day, int hour, int minute) {
        validate(year, month, day, hour, minute);
        this.year = year;
        this.month = month;
        this.day = day;
        this.hour = hour;
        this.minute = minute;
    }

    /**
     * Copy constructor.
     *
     * @param other the time to copy; must not be null
     */
    public Time(Time other) {
        this(other.year, other.month, other.day, other.hour, other.minute);
    }

    /**
     * Parses text of the form {@code year/month/day, hour:minute}, for example
     * {@code 2026/9/10, 17:30}. Extra spaces around the components are ignored.
     *
     * @param text the text to parse
     * @return the parsed time
     * @throws IllegalArgumentException if the text has the wrong format or
     *                                  contains out-of-range values
     */
    public static Time parse(String text) {
        if (text == null) {
            throw new IllegalArgumentException("No time was given.");
        }
        // Split the date and time, then read their individual number fields.
        String[] parts = text.trim().split(",", -1);
        if (parts.length != 2) {
            throw new IllegalArgumentException("Use year/month/day, hour:minute.");
        }
        String[] date = parts[0].trim().split("/", -1);
        String[] time = parts[1].trim().split(":", -1);
        if (date.length != 3 || time.length != 2) {
            throw new IllegalArgumentException("Use year/month/day, hour:minute.");
        }
        try {
            return new Time(Integer.parseInt(date[0].trim()), Integer.parseInt(date[1].trim()),
                    Integer.parseInt(date[2].trim()), Integer.parseInt(time[0].trim()),
                    Integer.parseInt(time[1].trim()));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Time must contain five whole numbers.");
        }
    }

    /**
     * Tells whether a year is a leap year: divisible by 4 and not by 100,
     * unless it is also divisible by 400.
     *
     * @param year the year to test
     * @return true if it is a leap year
     */
    public static boolean isLeapYear(int year) {
        return (year % 4 == 0 && year % 100 != 0) || year % 400 == 0;
    }

    /**
     * Returns the number of days in a month.
     *
     * @param year  the year (needed for February)
     * @param month the month, 1-12
     * @return the number of days in that month
     * @throws IllegalArgumentException if the month is not 1-12
     */
    public static int daysInMonth(int year, int month) {
        if (month < 1 || month > 12) {
            throw new IllegalArgumentException(
                    "Month must be between 1 and 12 (got " + month + ").");
        }
        // February has 29 days in a leap year; every other month is in the table.
        if (month == 2 && isLeapYear(year)) {
            return 29;
        }
        return DAYS_IN_MONTH[month - 1];
    }

    /** Checks all five components together and throws if any is invalid. */
    private static void validate(int year, int month, int day,
                                 int hour, int minute) {
        if (year < 1) {
            throw new IllegalArgumentException(
                    "Year must be a positive integer (got " + year + ").");
        }
        // The month is checked inside daysInMonth; the day depends on month and year.
        int maxDay = daysInMonth(year, month);
        if (day < 1 || day > maxDay) {
            throw new IllegalArgumentException("Day must be between 1 and "
                    + maxDay + " for " + year + "/" + month
                    + " (got " + day + ").");
        }
        if (hour < 0 || hour > 23) {
            throw new IllegalArgumentException(
                    "Hour must be between 0 and 23 (got " + hour + ").");
        }
        if (minute < 0 || minute > 59) {
            throw new IllegalArgumentException(
                    "Minute must be between 0 and 59 (got " + minute + ").");
        }
    }

    /**
     * Returns the year.
     *
     * @return the year
     */
    public int getYear() {
        return year;
    }

    /**
     * Returns the month, 1-12.
     *
     * @return the month, 1-12
     */
    public int getMonth() {
        return month;
    }

    /**
     * Returns the day of the month.
     *
     * @return the day of the month
     */
    public int getDay() {
        return day;
    }

    /**
     * Returns the hour, 0-23.
     *
     * @return the hour, 0-23
     */
    public int getHour() {
        return hour;
    }

    /**
     * Returns the minute, 0-59.
     *
     * @return the minute, 0-59
     */
    public int getMinute() {
        return minute;
    }

    /**
     * Sets the year. The resulting date must remain valid (for example
     * changing a Feb 29 date to a non-leap year is rejected).
     *
     * @param year the new year
     * @throws IllegalArgumentException if the result would be invalid
     */
    public void setYear(int year) {
        validate(year, month, day, hour, minute);
        this.year = year;
    }

    /**
     * Sets the month; the resulting date must remain valid.
     *
     * @param month the new month
     * @throws IllegalArgumentException if the result would be invalid
     */
    public void setMonth(int month) {
        validate(year, month, day, hour, minute);
        this.month = month;
    }

    /**
     * Sets the day of the month.
     *
     * @param day the new day
     * @throws IllegalArgumentException if the result would be invalid
     */
    public void setDay(int day) {
        validate(year, month, day, hour, minute);
        this.day = day;
    }

    /**
     * Sets the hour.
     *
     * @param hour the new hour, 0-23
     * @throws IllegalArgumentException if out of range
     */
    public void setHour(int hour) {
        validate(year, month, day, hour, minute);
        this.hour = hour;
    }

    /**
     * Sets the minute.
     *
     * @param minute the new minute, 0-59
     * @throws IllegalArgumentException if out of range
     */
    public void setMinute(int minute) {
        validate(year, month, day, hour, minute);
        this.minute = minute;
    }

    /**
     * Compares this time with another chronologically.
     *
     * @param value the time to compare with
     * @return negative if this time is earlier, 0 if equal, positive if later
     * @throws NullPointerException if the other value is null
     * @throws ClassCastException if the other value is not a Time
     */
    @Override
    public int compareTo(Object value) {
        if (value == null) {
            throw new NullPointerException("Cannot compare a time with null.");
        }
        if (!(value instanceof Time)) {
            throw new ClassCastException("A Time can only be compared with another Time.");
        }
        Time other = (Time) value;
        // Compare from the most significant field (year) down to the least
        // (minute); the first difference decides.
        int result = Integer.compare(year, other.year);
        if (result == 0) {
            result = Integer.compare(month, other.month);
        }
        if (result == 0) {
            result = Integer.compare(day, other.day);
        }
        if (result == 0) {
            result = Integer.compare(hour, other.hour);
        }
        if (result == 0) {
            result = Integer.compare(minute, other.minute);
        }
        return result;
    }

    /**
     * Tells whether this time is strictly earlier than another.
     *
     * @param other the other time
     * @return true if this time is before {@code other}
     */
    public boolean isBefore(Time other) {
        return compareTo(other) < 0;
    }

    /**
     * Two times are equal if all five components are equal.
     *
     * @param obj the object to compare with
     * @return true if equal
     */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }
        return compareTo((Time) obj) == 0;
    }

    @Override
    public int hashCode() {
        return (((year * 31 + month) * 31 + day) * 31 + hour) * 31 + minute;
    }

    /**
     * Formats the time as {@code year/month/day, hour:minute}, for example
     * {@code 2026/9/10, 17:30}. The result can be read back by
     * {@link #parse(String)}.
     *
     * @return the formatted time
     */
    @Override
    public String toString() {
        return String.format("%d/%d/%d, %d:%02d", year, month, day, hour, minute);
    }
}
