package dayplanner;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.FileNotFoundException;
import java.util.ArrayList;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;

/**
 * Swing user interface for the DayPlanner application.
 * <p>
 * The window presents the welcome screen and switches to a data-entry panel
 * when the user chooses Add or Search from the Commands menu. Activity data
 * is delegated to {@link DayPlanner}; this class handles display, input
 * conversion and user-facing error messages.
 *
 * @author Muhammad Shayan ([Redacted])
 * @version 3.0
 */
public class DayPlannerGUI {
    private final String filename;
    private final DayPlanner planner = new DayPlanner();
    private final JFrame frame = new JFrame("DayPlanner");
    private final JPanel content = new JPanel(new BorderLayout(10, 10));
    private boolean canSave = true;

    /**
     * Creates the window, loads the saved data file, and prepares the welcome
     * interface.
     *
     * @param filename file to load and save; must be a usable path
     */
    public DayPlannerGUI(String filename) {
        this.filename = filename;
        frame.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        frame.setJMenuBar(createMenuBar());
        frame.setContentPane(content);
        frame.setMinimumSize(new Dimension(650, 430));
        frame.setSize(760, 520);
        frame.setLocationRelativeTo(null);
        frame.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent event) {
                saveAndExit();
            }
        });
        try {
            planner.load(filename);
        } catch (FileNotFoundException | IllegalArgumentException ex) {
            canSave = false;
            JOptionPane.showMessageDialog(frame,
                    "Could not load activities:\n" + ex.getMessage(),
                    "DayPlanner", JOptionPane.ERROR_MESSAGE);
        }
        showWelcome();
    }

    /** Displays the application window. */
    public void show() {
        frame.setVisible(true);
    }

    private JMenuBar createMenuBar() {
        JMenuBar bar = new JMenuBar();
        JMenu commands = new JMenu("Commands");
        JMenuItem add = new JMenuItem("Add");
        JMenuItem search = new JMenuItem("Search");
        JMenuItem quit = new JMenuItem("Quit");
        add.addActionListener(event -> showForm(false));
        search.addActionListener(event -> showForm(true));
        quit.addActionListener(event -> saveAndExit());
        commands.add(add);
        commands.add(search);
        commands.addSeparator();
        commands.add(quit);
        bar.add(commands);
        return bar;
    }

    private void showWelcome() {
        JPanel welcome = new JPanel(new GridBagLayout());
        welcome.setBorder(BorderFactory.createEmptyBorder(30, 35, 30, 35));
        JLabel title = new JLabel("Welcome to DayPlanner.");
        title.setFont(title.getFont().deriveFont(22f));
        JLabel instructions = new JLabel("<html>Choose a command from the “Commands” menu above for<br>"
                + "adding an activity, searching activities, or quitting the program.</html>");
        instructions.setFont(instructions.getFont().deriveFont(14f));
        GridBagConstraints gc = new GridBagConstraints();
        gc.gridx = 0;
        gc.gridy = 0;
        gc.anchor = GridBagConstraints.WEST;
        gc.insets = new Insets(0, 0, 18, 0);
        welcome.add(title, gc);
        gc.gridy = 1;
        gc.insets = new Insets(0, 0, 0, 0);
        welcome.add(instructions, gc);
        content.removeAll();
        content.add(welcome, BorderLayout.CENTER);
        content.revalidate();
        content.repaint();
    }

    private void showForm(boolean searchMode) {
        content.removeAll();
        content.add(new ActivityForm(searchMode), BorderLayout.CENTER);
        content.revalidate();
        content.repaint();
    }

    private void saveAndExit() {
        if (!canSave) {
            frame.dispose();
            return;
        }
        try {
            planner.save(filename);
        } catch (FileNotFoundException ex) {
            JOptionPane.showMessageDialog(frame,
                    "Could not save activities:\n" + ex.getMessage(),
                    "Save error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        frame.dispose();
    }

    private final class ActivityForm extends JPanel {
        private static final long serialVersionUID = 1L;
        private final boolean searchMode;
        private final JComboBox<String> type = new JComboBox<String>();
        private final JTextField title = new JTextField(30);
        private final JTextField start = new JTextField(30);
        private final JTextField end = new JTextField(30);
        private final JTextField comment = new JTextField(30);
        private final JTextField location = new JTextField(30);
        private final JLabel locationLabel = new JLabel("Location:");
        private final JTextArea output = new JTextArea(8, 48);
        private final JPanel fields = new JPanel(new GridBagLayout());

        /** Builds either the add form or the search form. */
        ActivityForm(boolean searchMode) {
            super(new BorderLayout(10, 10));
            this.searchMode = searchMode;
            setBorder(BorderFactory.createEmptyBorder(12, 18, 12, 18));
            add(new JLabel(searchMode ? "Searching activities" : "Adding an activity"), BorderLayout.NORTH);
            buildFields();
            add(fields, BorderLayout.CENTER);
            add(buildOutput(), BorderLayout.SOUTH);
        }

        private void buildFields() {
            type.addItem("home");
            type.addItem("school");
            type.addItem("other");
            // A blank search selection means that all activity types match.
            if (searchMode) {
                type.setSelectedIndex(-1);
                type.setToolTipText("Leave blank to search all activity types.");
            }
            type.addActionListener(event -> updateLocationVisibility());

            // Keep the same field order on both screens so the controls feel
            // familiar when switching between Add and Search.
            addRow(0, "Activity type:", type);
            addRow(1, "Title / keywords:", title);
            addRow(2, "Starting time:", start);
            addRow(3, "Ending time:", end);
            addRow(4, "Comment:", comment);
            addRow(5, locationLabel, location);

            JPanel buttons = new JPanel();
            buttons.setLayout(new javax.swing.BoxLayout(buttons,
                    javax.swing.BoxLayout.Y_AXIS));
            JButton reset = new JButton("Reset");
            JButton action = new JButton(searchMode ? "Search" : "Add");
            reset.addActionListener(event -> resetFields());
            action.addActionListener(event -> performAction());
            reset.setAlignmentX(CENTER_ALIGNMENT);
            action.setAlignmentX(CENTER_ALIGNMENT);
            buttons.add(reset);
            buttons.add(javax.swing.Box.createVerticalStrut(8));
            buttons.add(action);
            // Keep the action buttons together on the right side of the form.
            GridBagConstraints gc = constraints(1, 2);
            gc.gridheight = 5;
            gc.anchor = GridBagConstraints.NORTH;
            gc.fill = GridBagConstraints.VERTICAL;
            fields.add(buttons, gc);
            updateLocationVisibility();
        }

        private void addRow(int row, String label, java.awt.Component input) {
            addRow(row, new JLabel(label), input);
        }

        private void addRow(int row, JLabel label, java.awt.Component input) {
            GridBagConstraints left = constraints(row, 0);
            left.anchor = GridBagConstraints.EAST;
            fields.add(label, left);
            GridBagConstraints right = constraints(row, 1);
            right.fill = GridBagConstraints.HORIZONTAL;
            right.weightx = 1.0;
            fields.add(input, right);
        }

        private GridBagConstraints constraints(int row, int column) {
            GridBagConstraints gc = new GridBagConstraints();
            gc.gridx = column;
            gc.gridy = row;
            gc.insets = new Insets(5, 5, 5, 5);
            return gc;
        }

        private JPanel buildOutput() {
            JPanel panel = new JPanel(new BorderLayout(4, 4));
            panel.add(new JLabel(searchMode ? "Search Results:" : "Messages:"), BorderLayout.NORTH);
            output.setEditable(false);
            output.setLineWrap(false);
            JScrollPane scrollPane = new JScrollPane(output,
                    JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                    JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
            panel.add(scrollPane, BorderLayout.CENTER);
            return panel;
        }

        private void updateLocationVisibility() {
            // Location is meaningful only for an activity outside home/school.
            boolean show = "other".equals(type.getSelectedItem());
            locationLabel.setVisible(show);
            location.setVisible(show);
            fields.revalidate();
            fields.repaint();
        }

        private void resetFields() {
            // The assignment specifies that Reset clears text fields only.
            title.setText("");
            start.setText("");
            end.setText("");
            comment.setText("");
            location.setText("");
            output.setText("");
        }

        private void performAction() {
            if (searchMode) {
                searchActivities();
            } else {
                addActivity();
            }
        }

        private void addActivity() {
            try {
                // Parsing first lets Time report malformed dates and numeric
                // components through the same message area as invariant errors.
                String selectedType = (String) type.getSelectedItem();
                Time from = Time.parse(start.getText());
                Time to = Time.parse(end.getText());
                Activity activity;
                if ("home".equals(selectedType)) {
                    activity = new HomeActivity(title.getText(), from, to, comment.getText());
                } else if ("school".equals(selectedType)) {
                    activity = new SchoolActivity(title.getText(), from, to, comment.getText());
                } else {
                    activity = new OtherActivity(title.getText(), from, to, comment.getText(), location.getText());
                }
                planner.addActivity(activity);
                output.setText("Activity added successfully:\n" + activity);
            } catch (IllegalArgumentException | NullPointerException ex) {
                output.setText("Unable to add activity: " + ex.getMessage() + "\nPlease correct the fields and try again.");
            }
        }

        private void searchActivities() {
            try {
                String selectedType = (String) type.getSelectedItem();
                String selectedTitle = title.getText();
                Time from = parseOptionalTime(start.getText());
                Time to = parseOptionalTime(end.getText());
                ArrayList<Activity> matches = planner.search(
                        selectedType == null ? "" : selectedType,
                        selectedTitle, from, to, comment.getText(), location.getText());
                if (matches.isEmpty()) {
                    output.setText("No matching activities found.");
                    return;
                }
                StringBuilder result = new StringBuilder();
                // Each concrete activity supplies its own details through
                // dynamic dispatch of toString().
                for (Activity activity : matches) {
                    result.append(activity).append('\n');
                }
                output.setText(result.toString());
                output.setCaretPosition(0);
            } catch (IllegalArgumentException | NullPointerException ex) {
                output.setText("Unable to search: " + ex.getMessage() + "\nPlease correct the fields and try again.");
            }
        }

        private Time parseOptionalTime(String value) {
            return value.trim().isEmpty() ? null : Time.parse(value);
        }
    }
}
