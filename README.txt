CIS*2430 (Fall 2026) - ASSIGNMENT THREE
Instructor: Fei Song
Student: Muhammad Shayan
Student ID: [Redacted] | Userid: mshaya01
Submission date: December 4, 2026

OVERVIEW
DayPlanner is a Swing application for creating and searching home, school and
other activities. Activity is an abstract superclass; HomeActivity,
SchoolActivity and OtherActivity are concrete activity types. DayPlanner keeps
all activities in one ArrayList<Activity> and maintains a HashMap index from
lower-case title words to activity positions. The interface is written with
standard Swing/AWT components and layout managers; no GUI builder is used.

COMPILE AND RUN
From inside mshaya01_a3, the directory containing dayplanner:

    javac -Xlint:all -d classes dayplanner/*.java
    java -cp classes dayplanner.DayPlanner [activities-file]

To regenerate the API documentation:

    javadoc -d javadoc -sourcepath . -subpackages dayplanner -author -version

The optional activities-file argument selects the file used to load and save
activities. If omitted, the application uses activities.txt in the current
directory. A missing file starts an empty planner. Choosing Quit or closing
the window saves the activities. An invalid input file is not overwritten.

USING THE GUI
Choose Add or Search from the Commands menu. The welcome screen, Add form,
and Search form are displayed in the same application window.

For Add, choose home, school or other. Enter a non-empty title, a starting
time, and an ending time. The starting time must be before the ending time.
Comments are optional. Location is shown and required for other activities;
it is hidden for home and school. Add displays the saved activity and any
validation error in the Messages area. Reset clears the text fields while
preserving the selected activity type.

For Search, select a type or leave the combo box blank to search all types.
Title keywords, either time bound, comment, and location are optional. The
starting bound must be before the ending bound when both are entered. Search
keywords match complete title words, ignoring case and order. Comment and
location filters match case-insensitive substrings. A location filter matches
only other activities. Results and input errors are shown in the scrollable
Search Results area. Reset clears text fields and keeps the selected type.

TIME FORMAT AND VALIDATION
Enter times as year/month/day, hour:minute, for example:

    2026/12/4, 17:30

Year must be positive; month, day, hour, and minute are checked, including
leap years. Invalid dates, malformed times, blank titles, missing locations,
and invalid time periods are reported so the user can correct the form.

DESIGN AND PRIVACY
- Time implements Comparable. Its comparison throws NullPointerException for
  null and ClassCastException for an object that is not a Time.
- Time values are copied when passed into or returned from Activity methods.
  Each concrete activity has a copy constructor. DayPlanner stores a copy of
  every added activity and returns copies from search.
- Activity is abstract. Equality methods use equals(Object), and each
  concrete activity supplies its type and details through overriding and
  dynamic dispatch.
- Constructors and mutators validate class invariants before changing state.
  The GUI catches invalid user input and displays a correction message.

TEST PLAN
Run the compile command above, then exercise the following cases:

1. Initial interface: check the window title, welcome instructions and the
   Commands menu. Select Add and Search in turn; select Quit and confirm that
   the window closes. Reopen and close with the window X button.
2. Add controls: check the three activity types, default home selection,
   required text fields, Add and Reset buttons, and scrollable Messages area.
   Select other and confirm Location appears; select home or school and confirm
   it disappears. Reset text, then confirm the selected type stays unchanged.
3. Add validation: add valid home, school and other activities. Try a blank
   title, malformed time, nonnumeric date component, impossible date, missing
   other location, and start equal to or after end. Each invalid entry should
   display an error and allow correction without closing the program.
4. Search controls: confirm the three type choices with an initially blank
   selection, the optional title/time/comment/location fields, Search and
   Reset buttons, and scrollable Search Results area. Confirm location appears
   only when other is selected. Reset should keep the selected type.
5. Search behavior: search with no filters, each type, keywords, one time bound,
   both bounds, comment text and location text. Try a missing keyword, an
   invalid time, equal or reversed bounds, and filters that produce no match.
   Confirm matching records and errors appear in the results area.
6. Time and object invariants: test leap and non-leap February, month lengths,
   invalid hour/minute, blank title/location, and reversed activity times.
   Check compareTo ordering, null comparison and mismatched-object comparison.
7. Privacy and persistence: add an activity, quit, restart with the same data
   file, and search for it. Check that comments and other locations persist.
   Confirm copying a Time or activity prevents changes through another
   reference from changing the planner's stored activity.

TEST RESULTS
Compiled all Java sources with the JDK compiler using -Xlint:all. A model
regression harness passed checks for leap-year validation, comparison ordering
and required exceptions, activity invariants, defensive copies, type/title/
time/comment/location filters, and save/load round-tripping. The GUI was not
visually exercised in this headless workspace; use the manual GUI cases above
on a desktop with Java Swing available.

DATA FILE FORMAT
Records use the assignment text format. Example:

type = "other"
title = "Buy Programming in Java"
start = "2026/12/4, 9:00"
end = "2026/12/4, 10:00"
comment = "Also buy stationery"
location = "Indigo in Guelph"

Home and school records omit location. Comment may be empty. The application
loads the file at startup and writes the full activity list on exit.
