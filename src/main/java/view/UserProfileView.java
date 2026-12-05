package view;

import interface_adapter.ViewManagerModel;
import interface_adapter.rankedProf.RankedProfessorViewModel;
import interface_adapter.userprofile.UserProfileState;
import interface_adapter.userprofile.UserProfileController;
import interface_adapter.userprofile.UserProfileViewModel;
import interface_adapter.userprofile.UserProfileViewModelListener;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.ScrollPaneConstants;
import javax.swing.SwingConstants;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Desktop;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;

/** Swing view that displays and manages the current user's profile. */
public class UserProfileView extends JPanel implements UserProfileViewModelListener {
    private static final Color NAVY = new Color(0x0F1B2D);
    private static final Color BLUE = new Color(0x1D4ED8);
    private static final Color GRAY = new Color(0x5B667E);
    private static final Color LIGHT_GRAY = new Color(0xC9CFDD);
    private static final Color BACKGROUND = new Color(0xF4F6FA);
    private static final Color SOFT_BLUE = new Color(0xF3F7FF);
    private static final String FONT = "SansSerif";

    private final UserProfileViewModel userProfileViewModel;
    private final ViewManagerModel viewManagerModel;
    private final JPanel content = new JPanel();
    private final JPanel activityCards = new JPanel(new BorderLayout());
    private final JTextField activitySearchField = new JTextField();
    private List<String> interestOptions = new ArrayList<>();
    private List<String> institutionOptions = new ArrayList<>();
    private boolean papersSortedByTitle;
    private boolean professorsSortedByName;
    private UserProfileController userProfileController;

    /**
     * Creates the profile view and subscribes it to profile state changes.
     *
     * @param userProfileViewModel source of profile display state
     * @param viewManagerModel model used to navigate between application views
     */
    public UserProfileView(UserProfileViewModel userProfileViewModel,
                           ViewManagerModel viewManagerModel) {
        this.userProfileViewModel = userProfileViewModel;
        this.viewManagerModel = viewManagerModel;
        userProfileViewModel.addListener(this);
        setLayout(new BorderLayout());
        setBackground(BACKGROUND);
        setPreferredSize(new Dimension(1100, 720));

        add(makeHeader(), BorderLayout.NORTH);

        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBackground(BACKGROUND);
        content.setBorder(BorderFactory.createEmptyBorder(24, 32, 32, 32));
        content.setAlignmentX(LEFT_ALIGNMENT);
        final JScrollPane scrollPane = new JScrollPane(content);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.setBackground(BACKGROUND);
        scrollPane.getViewport().setBackground(BACKGROUND);
        scrollPane.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        add(scrollPane, BorderLayout.CENTER);

        activitySearchField.setFont(new Font(FONT, Font.PLAIN, 13));
        activitySearchField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(LIGHT_GRAY),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)));
        activitySearchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent event) {
                renderActivityCards();
            }

            @Override
            public void removeUpdate(DocumentEvent event) {
                renderActivityCards();
            }

            @Override
            public void changedUpdate(DocumentEvent event) {
                renderActivityCards();
            }
        });
    }

    /**
     * Sets the controller used to submit profile actions.
     *
     * @param userProfileController controller for profile operations
     */
    public void setUserProfileController(UserProfileController userProfileController) {
        this.userProfileController = userProfileController;
    }

    /**
     * Sets the available research-interest and institution choices.
     *
     * @param interestOptions available research interests
     * @param institutionOptions available institutions
     */
    public void setPreferenceOptions(List<String> interestOptions,
                                     List<String> institutionOptions) {
        this.interestOptions = new ArrayList<>(interestOptions);
        this.institutionOptions = new ArrayList<>(institutionOptions);
    }

    private JPanel makeHeader() {
        final JPanel header = new JPanel(new BorderLayout(16, 0));
        header.setBackground(NAVY);
        header.setBorder(BorderFactory.createEmptyBorder(24, 36, 24, 36));

        final JPanel heading = new JPanel();
        heading.setOpaque(false);
        heading.setLayout(new BoxLayout(heading, BoxLayout.Y_AXIS));
        final JLabel eyebrow = new JLabel("CS RESEARCH FINDER");
        eyebrow.setFont(new Font(FONT, Font.BOLD, 11));
        eyebrow.setForeground(new Color(0xAFC3F8));
        eyebrow.setAlignmentX(LEFT_ALIGNMENT);
        final JLabel title = new JLabel("Your research profile");
        title.setFont(new Font(FONT, Font.BOLD, 28));
        title.setForeground(Color.WHITE);
        title.setAlignmentX(LEFT_ALIGNMENT);
        final JLabel subtitle = new JLabel("Your research interests, reading list, and outreach.");
        subtitle.setFont(new Font(FONT, Font.PLAIN, 13));
        subtitle.setForeground(new Color(0xC3CCE0));
        subtitle.setAlignmentX(LEFT_ALIGNMENT);
        heading.add(eyebrow);
        heading.add(Box.createVerticalStrut(6));
        heading.add(title);
        heading.add(Box.createVerticalStrut(4));
        heading.add(subtitle);
        header.add(heading, BorderLayout.WEST);

        final JButton backButton = new JButton("Back to home");
        backButton.setFont(new Font(FONT, Font.BOLD, 12));
        backButton.setForeground(Color.WHITE);
        backButton.setBackground(new Color(0x243650));
        backButton.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0x52627A)),
                BorderFactory.createEmptyBorder(9, 14, 9, 14)));
        backButton.setFocusPainted(false);
        backButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        backButton.addActionListener(event ->
                viewManagerModel.setCurrentViewName(RankedProfessorViewModel.VIEW_NAME));
        header.add(backButton, BorderLayout.EAST);
        return header;
    }

    /** Updates the displayed profile content from the latest view model state. */
    @Override
    public void stateChanged() {
        content.removeAll();
        final UserProfileState state = userProfileViewModel.getState();
        if (state.getError() != null) {
            final JPanel errorCard = makeCard();
            errorCard.add(makeMetadata(state.getError()));
            content.add(errorCard);
        } else if (state.getUsername() != null) {
            content.add(makeAccountCard(state));
            content.add(Box.createVerticalStrut(14));
            content.add(makeSummary(state));
            content.add(Box.createVerticalStrut(26));
            content.add(makeActivitySearch());
            content.add(Box.createVerticalStrut(14));
            activityCards.setOpaque(false);
            activityCards.setAlignmentX(LEFT_ALIGNMENT);
            activityCards.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));
            content.add(activityCards);
            renderActivityCards();
        }
        content.revalidate();
        content.repaint();
    }

    private JPanel makeAccountCard(UserProfileState state) {
        final JPanel card = makeCard();
        card.setLayout(new BorderLayout());
        card.setAlignmentX(LEFT_ALIGNMENT);
        final JPanel body = new JPanel();
        body.setOpaque(false);
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));

        final JPanel identity = new JPanel(new BorderLayout(14, 0));
        identity.setOpaque(false);
        final JLabel avatar = new JLabel(initials(state.getUsername()), SwingConstants.CENTER);
        avatar.setFont(new Font(FONT, Font.BOLD, 15));
        avatar.setForeground(BLUE);
        avatar.setBackground(new Color(0xE7EEFF));
        avatar.setOpaque(true);
        avatar.setPreferredSize(new Dimension(48, 48));
        identity.add(avatar, BorderLayout.WEST);

        final JPanel identityText = new JPanel();
        identityText.setOpaque(false);
        identityText.setLayout(new BoxLayout(identityText, BoxLayout.Y_AXIS));
        final JLabel name = new JLabel(state.getUsername());
        name.setFont(new Font(FONT, Font.BOLD, 19));
        name.setForeground(NAVY);
        final JLabel caption = new JLabel("Researcher account · Profile preferences");
        caption.setFont(new Font(FONT, Font.PLAIN, 13));
        caption.setForeground(GRAY);
        identityText.add(name);
        identityText.add(Box.createVerticalStrut(4));
        identityText.add(caption);
        identity.add(identityText, BorderLayout.CENTER);

        final JButton editPreferencesButton = new JButton("Edit preferences");
        editPreferencesButton.setFont(new Font(FONT, Font.BOLD, 12));
        editPreferencesButton.setForeground(BLUE);
        editPreferencesButton.setBackground(Color.WHITE);
        editPreferencesButton.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0xC9D7F5)),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)));
        editPreferencesButton.setFocusPainted(false);
        editPreferencesButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        editPreferencesButton.addActionListener(event -> editPreferences(state));
        identity.add(editPreferencesButton, BorderLayout.EAST);

        final JPanel details = new JPanel(new GridLayout(1, 2, 12, 0));
        details.setOpaque(false);
        details.setAlignmentX(LEFT_ALIGNMENT);
        details.setMaximumSize(new Dimension(Integer.MAX_VALUE, 72));
        details.add(makeDetail("RESEARCH INTERESTS", formatList(state.getInterests())));
        details.add(makeDetail("PREFERRED INSTITUTIONS", formatList(state.getInstitutions())));
        body.add(identity);
        body.add(Box.createVerticalStrut(18));
        body.add(details);
        card.add(body, BorderLayout.CENTER);
        return card;
    }

    private JPanel makeDetail(String title, String value) {
        final JPanel detail = new JPanel(new BorderLayout(0, 6));
        detail.setBackground(SOFT_BLUE);
        detail.setBorder(BorderFactory.createEmptyBorder(11, 13, 11, 13));
        final JLabel label = new JLabel(title);
        label.setFont(new Font(FONT, Font.BOLD, 10));
        label.setForeground(GRAY);
        final JLabel text = new JLabel("<html><div style='width:220px'>"
                + escapeHtml(value) + "</div></html>");
        text.setFont(new Font(FONT, Font.PLAIN, 14));
        text.setForeground(NAVY);
        detail.add(label, BorderLayout.NORTH);
        detail.add(text, BorderLayout.CENTER);
        return detail;
    }

    private JPanel makeSummary(UserProfileState state) {
        final JPanel summary = new JPanel(new GridLayout(1, 3, 12, 0));
        summary.setOpaque(false);
        summary.setAlignmentX(LEFT_ALIGNMENT);
        summary.setMaximumSize(new Dimension(Integer.MAX_VALUE, 62));
        int responses = 0;
        for (int i = 0; i < state.getContactedProfessorCount(); i++) {
            if (state.hasContactedProfessorResponded(i)) {
                responses++;
            }
        }
        summary.add(makeSummaryTile(state.getSavedPaperCount(), "SAVED PAPERS"));
        summary.add(makeSummaryTile(state.getContactedProfessorCount(),
                "PROFESSORS CONTACTED"));
        summary.add(makeSummaryTile(responses, "RESPONSES RECEIVED"));
        return summary;
    }

    private JPanel makeSummaryTile(int count, String caption) {
        final JPanel tile = new JPanel(new BorderLayout(10, 0));
        tile.setBackground(Color.WHITE);
        tile.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0xE4EAF2)),
                BorderFactory.createEmptyBorder(11, 14, 11, 14)));
        final JLabel number = new JLabel(Integer.toString(count));
        number.setFont(new Font(FONT, Font.BOLD, 20));
        number.setForeground(BLUE);
        final JLabel label = new JLabel(caption);
        label.setFont(new Font(FONT, Font.BOLD, 10));
        label.setForeground(GRAY);
        tile.add(number, BorderLayout.WEST);
        tile.add(label, BorderLayout.CENTER);
        return tile;
    }

    private JPanel makeActivitySearch() {
        final JPanel searchPanel = new JPanel(new BorderLayout(20, 0));
        searchPanel.setOpaque(false);
        final JPanel heading = new JPanel();
        heading.setOpaque(false);
        heading.setLayout(new BoxLayout(heading, BoxLayout.Y_AXIS));
        final JLabel title = new JLabel("Your activity");
        title.setFont(new Font(FONT, Font.BOLD, 19));
        title.setForeground(NAVY);
        final JLabel subtitle = new JLabel("Keep track of what you read and who you reach out to.");
        subtitle.setFont(new Font(FONT, Font.PLAIN, 12));
        subtitle.setForeground(GRAY);
        heading.add(title);
        heading.add(Box.createVerticalStrut(3));
        heading.add(subtitle);
        searchPanel.add(heading, BorderLayout.WEST);
        activitySearchField.setToolTipText("Search papers and contacted professors");
        activitySearchField.setPreferredSize(new Dimension(250, 38));
        searchPanel.add(activitySearchField, BorderLayout.EAST);
        searchPanel.setAlignmentX(LEFT_ALIGNMENT);
        searchPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));
        return searchPanel;
    }

    private void renderActivityCards() {
        final UserProfileState state = userProfileViewModel.getState();
        if (state.getUsername() == null) {
            return;
        }
        final String query = activitySearchField.getText().trim()
                .toLowerCase(Locale.ROOT);
        final List<Integer> papers = matchingPaperIndexes(state, query);
        final List<Integer> professors = matchingProfessorIndexes(state, query);
        final List<Integer> sortedPapers = sortSavedPaperIndexes(
                state, papers, papersSortedByTitle);
        final List<Integer> sortedProfessors = sortContactedProfessorIndexes(
                state, professors, professorsSortedByName);

        final JPanel row = new JPanel(new GridBagLayout());
        row.setOpaque(false);
        row.setAlignmentX(LEFT_ALIGNMENT);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));
        final GridBagConstraints savedPapersConstraints = new GridBagConstraints();
        savedPapersConstraints.gridx = 0;
        savedPapersConstraints.gridy = 0;
        savedPapersConstraints.weightx = 0.42;
        savedPapersConstraints.weighty = 1;
        savedPapersConstraints.fill = GridBagConstraints.BOTH;
        savedPapersConstraints.insets = new java.awt.Insets(0, 0, 0, 9);
        row.add(makeSavedPapersCard(state, sortedPapers,
                state.getSavedPaperCount() > 0 && papers.isEmpty() && !query.isEmpty(),
                state.getUsername()), savedPapersConstraints);

        final GridBagConstraints professorsConstraints = new GridBagConstraints();
        professorsConstraints.gridx = 1;
        professorsConstraints.gridy = 0;
        professorsConstraints.weightx = 0.58;
        professorsConstraints.weighty = 1;
        professorsConstraints.fill = GridBagConstraints.BOTH;
        professorsConstraints.insets = new java.awt.Insets(0, 9, 0, 0);
        row.add(makeContactedProfessorsCard(state, sortedProfessors,
                state.getContactedProfessorCount() > 0 && professors.isEmpty()
                        && !query.isEmpty(),
                state.getUsername()), professorsConstraints);
        activityCards.removeAll();
        activityCards.add(row, BorderLayout.CENTER);
        activityCards.revalidate();
        activityCards.repaint();
    }

    private List<Integer> matchingPaperIndexes(UserProfileState state, String query) {
        final List<Integer> matches = new ArrayList<>();
        for (int i = 0; i < state.getSavedPaperCount(); i++) {
            if (matchesPaper(state, i, query)) {
                matches.add(i);
            }
        }
        return matches;
    }

    private boolean matchesPaper(UserProfileState state, int index, String query) {
        if (query.isEmpty()) {
            return true;
        }
        final String searchable = state.getSavedPaperTitle(index) + " "
                + String.join(" ", state.getSavedPaperAuthors(index)) + " "
                + state.getSavedPaperAbstractText(index) + " "
                + state.getSavedPaperYear(index);
        return matchesQuery(searchable, query);
    }

    private List<Integer> matchingProfessorIndexes(UserProfileState state, String query) {
        final List<Integer> matches = new ArrayList<>();
        for (int i = 0; i < state.getContactedProfessorCount(); i++) {
            if (matchesProfessor(state, i, query)) {
                matches.add(i);
            }
        }
        return matches;
    }

    private boolean matchesProfessor(UserProfileState state, int index, String query) {
        if (query.isEmpty()) {
            return true;
        }
        final String response = state.hasContactedProfessorResponded(index)
                ? "responded" : "awaiting response";
        final String searchable = state.getContactedProfessorName(index) + " "
                + state.getContactedProfessorInstitution(index) + " "
                + state.getContactedProfessorContactedOn(index) + " " + response;
        return matchesQuery(searchable, query);
    }

    static boolean matchesQuery(String searchable, String query) {
        final String normalized = searchable.toLowerCase(Locale.ROOT);
        for (String term : query.split("\\s+")) {
            if (!normalized.contains(term)) {
                return false;
            }
        }
        return true;
    }

    private List<Integer> sortSavedPaperIndexes(
            UserProfileState state, List<Integer> papers, boolean sortByTitle) {
        final List<Integer> sortedPapers = new ArrayList<>(papers);
        if (sortByTitle) {
            sortedPapers.sort(Comparator.comparing(index -> state.getSavedPaperTitle(index),
                    String.CASE_INSENSITIVE_ORDER));
        } else {
            Collections.reverse(sortedPapers);
        }
        return sortedPapers;
    }

    private List<Integer> sortContactedProfessorIndexes(
            UserProfileState state, List<Integer> professors, boolean sortByName) {
        final List<Integer> sortedProfessors = new ArrayList<>(professors);
        if (sortByName) {
            sortedProfessors.sort(Comparator.comparing(
                    state::getContactedProfessorName, String.CASE_INSENSITIVE_ORDER));
        } else {
            sortedProfessors.sort(Comparator.comparing(
                    state::getContactedProfessorContactedOn).reversed());
        }
        return sortedProfessors;
    }

    private JPanel makeSavedPapersCard(UserProfileState state, List<Integer> papers,
                                       boolean noMatches,
                                       String username) {
        final JPanel card = makeCard();
        addSectionHeading(card, "Saved papers", papers.size(),
                new String[]{"Recently saved", "Title A-Z"}, papersSortedByTitle,
                selected -> {
                    papersSortedByTitle = "Title A-Z".equals(selected);
                    renderActivityCards();
                });
        if (papers.isEmpty()) {
            card.add(makeEmptyMessage(noMatches
                    ? "No saved papers match your search."
                    : "No saved papers yet. Browse professors' work to start "
                    + "building your reading list."));
        } else {
            for (int paperIndex : papers) {
                final String paperTitle = state.getSavedPaperTitle(paperIndex);
                final JButton paperButton = makeLinkButton(paperTitle);
                paperButton.addActionListener(event ->
                        openPaper(state.getSavedPaperUrl(paperIndex)));
                final JPanel paperRow = new JPanel(new BorderLayout(8, 0));
                paperRow.setOpaque(false);
                paperRow.add(paperButton, BorderLayout.CENTER);
                final JButton removeButton = new JButton("Remove");
                removeButton.setFont(new Font(FONT, Font.PLAIN, 11));
                removeButton.setForeground(new Color(0xB91C1C));
                removeButton.setBorderPainted(false);
                removeButton.setContentAreaFilled(false);
                removeButton.setFocusPainted(false);
                removeButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                removeButton.addActionListener(event -> removeSavedPaper(
                        username, state.getSavedPaperId(paperIndex), paperTitle));
                paperRow.add(removeButton, BorderLayout.EAST);
                card.add(paperRow);
                final int year = state.getSavedPaperYear(paperIndex);
                final String authors = String.join(", ", state.getSavedPaperAuthors(paperIndex));
                final String metadata = year > 0 ? authors + " · " + year : authors;
                card.add(makeWrappedMetadata(metadata.isBlank() ? "Research paper" : metadata));
                card.add(Box.createVerticalStrut(12));
            }
        }
        return card;
    }

    private JPanel makeContactedProfessorsCard(
            UserProfileState state, List<Integer> sortedProfessors,
            boolean noMatches, String username) {
        final JPanel card = makeCard();
        addSectionHeading(card, "Contacted professors", sortedProfessors.size(),
                new String[]{"Most recent", "Name A-Z"}, professorsSortedByName,
                selected -> {
                    professorsSortedByName = "Name A-Z".equals(selected);
                    renderActivityCards();
                });
        if (sortedProfessors.isEmpty()) {
            card.add(makeEmptyMessage(noMatches
                    ? "No contacted professors match your search."
                    : "No professors marked as contacted yet. They’ll appear "
                    + "here when you reach out."));
        } else {
            for (int professorIndex : sortedProfessors) {
                final String professorName = state.getContactedProfessorName(professorIndex);
                final JButton professorButton = makeLinkButton(professorName);
                professorButton.addActionListener(event ->
                        showProfessor(state, professorIndex));
                card.add(professorButton);
                card.add(makeMetadata(
                        state.getContactedProfessorInstitution(professorIndex)));
                card.add(makeStatus(state, professorIndex, username));
                card.add(Box.createVerticalStrut(10));
            }
        }
        return card;
    }

    private JPanel makeCard() {
        final JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0xE1E7F0)),
                BorderFactory.createEmptyBorder(18, 18, 18, 18)));
        card.setAlignmentX(LEFT_ALIGNMENT);
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));
        return card;
    }

    private void addSectionHeading(JPanel card, String title, int count,
                                   String[] sortOptions, boolean sortedAlphabetically,
                                   java.util.function.Consumer<String> sortAction) {
        final JPanel heading = new JPanel(new BorderLayout(8, 0));
        heading.setOpaque(false);
        final JLabel label = new JLabel(title);
        label.setFont(new Font(FONT, Font.BOLD, 15));
        label.setForeground(NAVY);
        final JLabel badge = new JLabel(Integer.toString(count), JLabel.CENTER);
        badge.setFont(new Font(FONT, Font.BOLD, 11));
        badge.setForeground(BLUE);
        badge.setBackground(new Color(0xEFF4FF));
        badge.setOpaque(true);
        badge.setBorder(BorderFactory.createEmptyBorder(3, 8, 3, 8));
        final JPanel controls = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        controls.setOpaque(false);
        final JComboBox<String> sortSelector = new JComboBox<>(sortOptions);
        sortSelector.setFont(new Font(FONT, Font.PLAIN, 11));
        sortSelector.setSelectedIndex(sortedAlphabetically ? 1 : 0);
        sortSelector.addActionListener(event ->
                sortAction.accept((String) sortSelector.getSelectedItem()));
        controls.add(sortSelector);
        controls.add(badge);
        heading.add(label, BorderLayout.WEST);
        heading.add(controls, BorderLayout.EAST);
        heading.setMaximumSize(new Dimension(Integer.MAX_VALUE, 28));
        card.add(heading);
        card.add(Box.createVerticalStrut(16));
    }

    private JButton makeLinkButton(String text) {
        final JButton button = new JButton("<html><div style='width:300px'>"
                + escapeHtml(text) + "</div></html>");
        button.setFont(new Font(FONT, Font.BOLD, 13));
        button.setForeground(BLUE);
        button.setHorizontalAlignment(JButton.LEFT);
        button.setAlignmentX(LEFT_ALIGNMENT);
        button.setBorderPainted(false);
        button.setContentAreaFilled(false);
        button.setFocusPainted(false);
        button.setMargin(new java.awt.Insets(0, 0, 0, 0));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return button;
    }

    private JLabel makeMetadata(String text) {
        final JLabel label = new JLabel(text);
        label.setFont(new Font(FONT, Font.PLAIN, 12));
        label.setForeground(GRAY);
        label.setAlignmentX(LEFT_ALIGNMENT);
        return label;
    }

    private JLabel makeWrappedMetadata(String text) {
        final JLabel label = new JLabel("<html><div style='width:260px'>"
                + escapeHtml(text) + "</div></html>");
        label.setFont(new Font(FONT, Font.PLAIN, 12));
        label.setForeground(GRAY);
        label.setAlignmentX(LEFT_ALIGNMENT);
        return label;
    }

    private String initials(String username) {
        final String[] words = username.trim().split("\\s+");
        if (words.length == 0 || words[0].isEmpty()) {
            return "?";
        }
        final StringBuilder result = new StringBuilder();
        for (int i = 0; i < Math.min(words.length, 2); i++) {
            result.append(words[i].charAt(0));
        }
        return result.toString().toUpperCase();
    }

    private String escapeHtml(String text) {
        return text.replace("&", "&amp;").replace("<", "&lt;")
                .replace(">", "&gt;").replace("\"", "&quot;")
                .replace("'", "&#39;");
    }

    private JLabel makeEmptyMessage(String text) {
        final JLabel label = makeMetadata("<html><div style='width:230px'>"
                + text + "</div></html>");
        label.setBorder(BorderFactory.createEmptyBorder(2, 0, 4, 0));
        return label;
    }

    private JPanel makeStatus(UserProfileState state, int professorIndex, String username) {
        final JPanel row = new JPanel();
        row.setLayout(new BoxLayout(row, BoxLayout.Y_AXIS));
        row.setOpaque(false);
        row.setAlignmentX(LEFT_ALIGNMENT);
        final boolean responded = state.hasContactedProfessorResponded(professorIndex);
        final JPanel statusRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 5));
        statusRow.setOpaque(false);
        final JLabel status = new JLabel(responded ? "Responded" : "Awaiting response");
        status.setFont(new Font(FONT, Font.BOLD, 10));
        status.setForeground(responded ? new Color(0x166534) : GRAY);
        status.setBackground(responded ? new Color(0xDCFCE7) : new Color(0xEEF1F5));
        status.setOpaque(true);
        status.setBorder(BorderFactory.createEmptyBorder(3, 7, 3, 7));
        statusRow.add(status);
        statusRow.add(Box.createHorizontalStrut(8));
        statusRow.add(makeMetadata(
                "Contacted " + state.getContactedProfessorContactedOn(professorIndex)));
        final JButton responseButton = new JButton(
                responded ? "Undo" : "Mark responded");
        responseButton.setFont(new Font(FONT, Font.PLAIN, 11));
        responseButton.setForeground(BLUE);
        responseButton.setBorderPainted(false);
        responseButton.setContentAreaFilled(false);
        responseButton.setFocusPainted(false);
        responseButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        responseButton.addActionListener(event -> {
            if (userProfileController != null) {
                userProfileController.updateContactResponseStatus(username,
                        state.getContactedProfessorName(professorIndex),
                        state.getContactedProfessorInstitution(professorIndex), !responded);
            }
        });
        statusRow.add(Box.createHorizontalStrut(8));
        statusRow.add(responseButton);
        row.add(statusRow);
        return row;
    }

    private String formatList(List<String> values) {
        return values.isEmpty() ? "None added" : String.join(", ", values);
    }

    private void editPreferences(UserProfileState state) {
        final List<JCheckBox> interestCheckboxes = new ArrayList<>();
        final List<JCheckBox> institutionCheckboxes = new ArrayList<>();
        final JPanel form = new JPanel(new GridLayout(0, 1, 0, 10));
        form.add(makePreferenceSelector("Research interests", interestOptions,
                state.getInterests(), interestCheckboxes));
        form.add(makePreferenceSelector("Preferred institutions", institutionOptions,
                state.getInstitutions(), institutionCheckboxes));
        final int result = JOptionPane.showConfirmDialog(this, form,
                "Edit profile preferences", JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE);
        if (result == JOptionPane.OK_OPTION && userProfileController != null) {
            userProfileController.updateUserPreferences(state.getUsername(),
                    getSelectedPreferences(interestCheckboxes),
                    getSelectedPreferences(institutionCheckboxes));
        }
    }

    private JPanel makePreferenceSelector(String title, List<String> options,
                                          List<String> selectedOptions,
                                          List<JCheckBox> checkboxes) {
        final JPanel selector = new JPanel(new BorderLayout(0, 6));
        selector.setOpaque(false);
        selector.add(new JLabel(title), BorderLayout.NORTH);

        final JPanel choices = new JPanel();
        choices.setLayout(new BoxLayout(choices, BoxLayout.Y_AXIS));
        choices.setBackground(Color.WHITE);
        final LinkedHashSet<String> allOptions = new LinkedHashSet<>(options);
        for (String option : allOptions) {
            final JCheckBox checkbox = new JCheckBox(option, selectedOptions.contains(option));
            checkbox.setFont(new Font(FONT, Font.PLAIN, 12));
            checkbox.setOpaque(false);
            checkboxes.add(checkbox);
            choices.add(checkbox);
        }
        if (allOptions.isEmpty()) {
            choices.add(makeMetadata("No options are available right now."));
        }

        final JScrollPane scrollPane = new JScrollPane(choices);
        scrollPane.setPreferredSize(new Dimension(360, 130));
        selector.add(scrollPane, BorderLayout.CENTER);
        return selector;
    }

    private List<String> getSelectedPreferences(List<JCheckBox> checkboxes) {
        final List<String> selected = new ArrayList<>();
        for (JCheckBox checkbox : checkboxes) {
            if (checkbox.isSelected()) {
                selected.add(checkbox.getText());
            }
        }
        return selected;
    }

    private void removeSavedPaper(String username, String paperId, String paperTitle) {
        final int result = JOptionPane.showConfirmDialog(this,
                "Remove \"" + paperTitle + "\" from your saved papers?",
                "Remove saved paper", JOptionPane.YES_NO_OPTION);
        if (result == JOptionPane.YES_OPTION && userProfileController != null) {
            userProfileController.removeSavedPaper(username, paperId);
        }
    }

    private void openPaper(String url) {
        if (url == null || url.isBlank()) {
            JOptionPane.showMessageDialog(this, "This paper does not have an available link.",
                    "Paper unavailable", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        if (!Desktop.isDesktopSupported()
                || !Desktop.getDesktop().isSupported(Desktop.Action.BROWSE)) {
            JOptionPane.showMessageDialog(this, "This device cannot open web links.",
                    "Unable to open paper", JOptionPane.ERROR_MESSAGE);
            return;
        }
        try {
            Desktop.getDesktop().browse(new URI(url));
        } catch (IOException | URISyntaxException exception) {
            JOptionPane.showMessageDialog(this, "Unable to open the paper link: "
                    + exception.getMessage(), "Unable to open paper", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void showProfessor(UserProfileState state, int professorIndex) {
        JOptionPane.showMessageDialog(this,
                state.getContactedProfessorName(professorIndex) + "\n"
                        + state.getContactedProfessorInstitution(professorIndex)
                        + "\nContacted on "
                        + state.getContactedProfessorContactedOn(professorIndex)
                        + "\n" + (state.hasContactedProfessorResponded(professorIndex)
                        ? "Responded" : "No response yet"),
                "Professor", JOptionPane.INFORMATION_MESSAGE);
    }
}
