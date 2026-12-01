package view;

import interface_adapter.signup.SignupController;
import interface_adapter.signup.SignupState;
import interface_adapter.signup.SignupViewModel;
import interface_adapter.signup.SignupViewModelListener;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.List;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTextField;

/**
 * The signup screen: a navy panel on the left and the signup form on the right.
 */
public class SignupView extends JPanel implements ActionListener, SignupViewModelListener {

    private static final Color NAVY = new Color(0x0F1B2D);
    private static final Color BLUE = new Color(0x1D4ED8);
    private static final Color GRAY = new Color(0x5B667E);
    private static final Color LIGHT_GRAY = new Color(0xC9CFDD);
    private static final String FONT = "SansSerif";

    private final SignupViewModel signupViewModel;
    private SignupController signupController;

    private final JTextField usernameField = new JTextField();
    private final JPasswordField passwordField = new JPasswordField();
    private final JPasswordField repeatPasswordField = new JPasswordField();
    private final JPanel topicsPanel = new JPanel();
    private final JPanel locationsPanel = new JPanel();
    private final JLabel errorLabel = new JLabel(" ");
    private final JButton signupButton = new JButton("Sign up");
    private final JButton backButton = new JButton("Log in");

    private final List<JCheckBox> topicBoxes = new ArrayList<>();
    private final List<JCheckBox> locationBoxes = new ArrayList<>();
    private List<String> shownTopicOptions = new ArrayList<>();
    private List<String> shownLocationOptions = new ArrayList<>();

    /**
     * Creates the signup view and listens for view model changes.
     *
     * @param signupViewModel the view model that holds the screen's state
     */
    public SignupView(SignupViewModel signupViewModel) {
        this.signupViewModel = signupViewModel;
        this.signupViewModel.addListener(this);

        setLayout(new BorderLayout());
        setPreferredSize(new Dimension(900, 560));
        add(makeNamePanel(), BorderLayout.WEST);
        add(makeFormPanel(), BorderLayout.CENTER);

        signupButton.addActionListener(this);
        backButton.addActionListener(this);
        repeatPasswordField.addActionListener(this);
    }

    /**
     * Makes the navy panel on the left with the app name.
     *
     * @return the left panel
     */
    private JPanel makeNamePanel() {
        final JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(NAVY);
        panel.setPreferredSize(new Dimension(280, 0));
        panel.setBorder(BorderFactory.createEmptyBorder(0, 40, 0, 40));

        final JLabel title = new JLabel("CS Research Finder");
        title.setFont(new Font(FONT, Font.BOLD, 28));
        title.setForeground(Color.WHITE);

        final JLabel tagline = new JLabel("<html>Pick your research areas to get matched "
                + "with professors.</html>");
        tagline.setFont(new Font(FONT, Font.PLAIN, 15));
        tagline.setForeground(new Color(0xC3CCE0));

        title.setAlignmentX(LEFT_ALIGNMENT);
        tagline.setAlignmentX(LEFT_ALIGNMENT);

        panel.add(Box.createVerticalGlue());
        panel.add(title);
        panel.add(Box.createVerticalStrut(10));
        panel.add(tagline);
        panel.add(Box.createVerticalGlue());
        return panel;
    }

    /**
     * Makes the panel on the right with the signup form.
     *
     * @return the form panel
     */
    private JPanel makeFormPanel() {
        final JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(0, 40, 0, 40));

        final JLabel heading = new JLabel("Create your account");
        heading.setFont(new Font(FONT, Font.BOLD, 26));
        heading.setForeground(NAVY);
        heading.setAlignmentX(LEFT_ALIGNMENT);

        styleField(usernameField);
        styleField(passwordField);
        styleField(repeatPasswordField);
        styleCheckboxPanel(topicsPanel);
        styleCheckboxPanel(locationsPanel);

        errorLabel.setForeground(new Color(0xB91C1C));
        errorLabel.setAlignmentX(LEFT_ALIGNMENT);

        signupButton.setFont(new Font(FONT, Font.BOLD, 15));
        signupButton.setBackground(BLUE);
        signupButton.setForeground(Color.WHITE);
        signupButton.setOpaque(true);
        signupButton.setBorderPainted(false);
        signupButton.setFocusPainted(false);
        signupButton.setPreferredSize(new Dimension(300, 42));
        signupButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        signupButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        signupButton.setAlignmentX(LEFT_ALIGNMENT);

        backButton.setForeground(BLUE);
        backButton.setContentAreaFilled(false);
        backButton.setBorderPainted(false);
        backButton.setFocusPainted(false);
        backButton.setMargin(new Insets(0, 6, 0, 0));
        backButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        // "Already have an account? Log in"
        final JPanel loginRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        loginRow.setBackground(Color.WHITE);
        loginRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
        final JLabel haveAccount = new JLabel("Already have an account?");
        haveAccount.setForeground(GRAY);
        loginRow.add(haveAccount);
        loginRow.add(backButton);
        loginRow.setAlignmentX(LEFT_ALIGNMENT);

        panel.add(Box.createVerticalGlue());
        panel.add(heading);
        panel.add(Box.createVerticalStrut(16));
        panel.add(makeLabel("Username"));
        panel.add(Box.createVerticalStrut(4));
        panel.add(usernameField);
        panel.add(Box.createVerticalStrut(10));
        panel.add(makePasswordRow());
        panel.add(Box.createVerticalStrut(12));
        panel.add(makeCheckboxRow());
        panel.add(Box.createVerticalStrut(8));
        panel.add(errorLabel);
        panel.add(Box.createVerticalStrut(8));
        panel.add(signupButton);
        panel.add(Box.createVerticalStrut(8));
        panel.add(loginRow);
        panel.add(Box.createVerticalGlue());
        return panel;
    }

    /**
     * Makes a row with the two password fields side by side.
     *
     * @return the row panel
     */
    private JPanel makePasswordRow() {
        final JPanel row = new JPanel(new GridLayout(1, 2, 12, 0));
        row.setBackground(Color.WHITE);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 66));
        row.setAlignmentX(LEFT_ALIGNMENT);
        row.add(makeLabeled("Password", passwordField));
        row.add(makeLabeled("Repeat password", repeatPasswordField));
        return row;
    }

    /**
     * Makes a row with the research area and location checkbox lists side by side.
     *
     * @return the row panel
     */
    private JPanel makeCheckboxRow() {
        final JPanel row = new JPanel(new GridLayout(1, 2, 12, 0));
        row.setBackground(Color.WHITE);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 140));
        row.setAlignmentX(LEFT_ALIGNMENT);
        row.add(makeLabeled("Research areas (pick at least one)", makeScrollPane(topicsPanel)));
        row.add(makeLabeled("Locations (optional)", makeScrollPane(locationsPanel)));
        return row;
    }

    /**
     * Puts a small label above a component.
     *
     * @param text the label text
     * @param component the component to label
     * @return a panel holding both
     */
    private JPanel makeLabeled(String text, java.awt.Component component) {
        final JPanel panel = new JPanel(new BorderLayout(0, 4));
        panel.setBackground(Color.WHITE);
        panel.add(makeLabel(text), BorderLayout.NORTH);
        panel.add(component, BorderLayout.CENTER);
        return panel;
    }

    /**
     * Makes a small bold label for above a field.
     *
     * @param text the label text
     * @return the label
     */
    private JLabel makeLabel(String text) {
        final JLabel label = new JLabel(text);
        label.setFont(new Font(FONT, Font.BOLD, 12));
        label.setForeground(GRAY);
        label.setAlignmentX(LEFT_ALIGNMENT);
        return label;
    }

    /**
     * Gives a text field a thin border with some padding inside.
     *
     * @param field the field to style
     */
    private void styleField(JTextField field) {
        field.setFont(new Font(FONT, Font.PLAIN, 14));
        field.setPreferredSize(new Dimension(200, 36));
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(LIGHT_GRAY),
                BorderFactory.createEmptyBorder(4, 10, 4, 10)));
        field.setAlignmentX(LEFT_ALIGNMENT);
    }

    /**
     * Sets up a panel to hold a vertical list of checkboxes.
     *
     * @param panel the panel to style
     */
    private void styleCheckboxPanel(JPanel panel) {
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(Color.WHITE);
    }

    /**
     * Wraps a checkbox panel in a bordered scroll pane.
     *
     * @param content the checkbox panel
     * @return the scroll pane
     */
    private JScrollPane makeScrollPane(JPanel content) {
        final JScrollPane scrollPane = new JScrollPane(content);
        scrollPane.setBorder(BorderFactory.createLineBorder(LIGHT_GRAY));
        scrollPane.setPreferredSize(new Dimension(180, 110));
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        return scrollPane;
    }

    /**
     * Fills a panel with one checkbox for each option, replacing any that were there.
     *
     * @param panel the panel to fill
     * @param boxes the list that keeps track of the checkboxes
     * @param options the names to show
     */
    private void fillCheckboxes(JPanel panel, List<JCheckBox> boxes, List<String> options) {
        panel.removeAll();
        boxes.clear();
        for (String option : options) {
            final JCheckBox box = new JCheckBox(option);
            box.setFont(new Font(FONT, Font.PLAIN, 12));
            box.setForeground(GRAY);
            box.setOpaque(false);
            box.setFocusPainted(false);
            boxes.add(box);
            panel.add(box);
        }
        panel.revalidate();
        panel.repaint();
    }

    /**
     * Returns the names of the checkboxes that are ticked.
     *
     * @param boxes the checkboxes to look at
     * @return the ticked names, in order (an empty list if none)
     */
    private List<String> getSelected(List<JCheckBox> boxes) {
        final List<String> selected = new ArrayList<>();
        for (JCheckBox box : boxes) {
            if (box.isSelected()) {
                selected.add(box.getText());
            }
        }
        return selected;
    }

    /**
     * Handles clicks on the buttons and enter in the repeat password field.
     *
     * @param evt the event that happened
     */
    @Override
    public void actionPerformed(ActionEvent evt) {
        if (signupController == null) {
            return;
        }
        if (evt.getSource() == backButton) {
            signupController.switchToLoginView();
        }
        else {
            signupController.execute(usernameField.getText(),
                    new String(passwordField.getPassword()),
                    new String(repeatPasswordField.getPassword()),
                    getSelected(topicBoxes),
                    getSelected(locationBoxes));
        }
    }

    /**
     * Updates the screen when the view model's state changes.
     */
    @Override
    public void stateChanged() {
        final SignupState state = signupViewModel.getState();

        // rebuild the checkboxes only if the options changed, so ticks survive an error
        if (!state.getTopicOptions().equals(shownTopicOptions)) {
            shownTopicOptions = new ArrayList<>(state.getTopicOptions());
            fillCheckboxes(topicsPanel, topicBoxes, shownTopicOptions);
        }
        if (!state.getLocationOptions().equals(shownLocationOptions)) {
            shownLocationOptions = new ArrayList<>(state.getLocationOptions());
            fillCheckboxes(locationsPanel, locationBoxes, shownLocationOptions);
        }

        final String error = state.getError();
        if (error == null || error.isBlank()) {
            errorLabel.setText(" ");
        }
        else {
            errorLabel.setText(error);
            passwordField.setText("");
            repeatPasswordField.setText("");
        }

        // a successful signup: clear the form for the next person
        if (!state.getCreatedUsername().isEmpty()) {
            usernameField.setText("");
            passwordField.setText("");
            repeatPasswordField.setText("");
            for (JCheckBox box : topicBoxes) {
                box.setSelected(false);
            }
            for (JCheckBox box : locationBoxes) {
                box.setSelected(false);
            }
            errorLabel.setText(" ");
        }
    }

    /**
     * Returns the name used to switch to this view.
     *
     * @return the view name
     */
    public String getViewName() {
        return SignupViewModel.VIEW_NAME;
    }

    /**
     * Sets the controller that this view calls when the user acts.
     *
     * @param signupController the signup controller
     */
    public void setSignupController(SignupController signupController) {
        this.signupController = signupController;
    }
}