package view;

import entities.ResearchPaper;
import interface_adapter.professor_pages.ProfessorPageController;
import interface_adapter.professor_pages.ProfessorPageState;
import interface_adapter.professor_pages.ProfessorPageViewModel;
import interface_adapter.professor_pages.ProfessorPageViewModelListener;
import interface_adapter.userprofile.UserProfileController;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.UncheckedIOException;
import java.net.URI;
import java.util.NoSuchElementException;
import java.util.function.Supplier;

import interface_adapter.ViewManagerModel;

// May need to change the imports depending on name
import interface_adapter.rankedProf.RankedProfessorViewModel;
import interface_adapter.userprofile.UserProfileViewModel;

/**
 * Displays a professor's information and publications.
 */
public class ProfessorPageView extends JPanel implements ActionListener, ProfessorPageViewModelListener {

    private final ViewManagerModel viewManagerModel;
    private static final Color NAVY = new Color(0x0F1B2D);
    private static final Color BLUE = new Color(0x1D4ED8);
    private static final Color GRAY = new Color(0x5B667E);
    private static final Color LIGHT_GRAY = new Color(0xC9CFDD);
    private static final String FONT = "SansSerif";

    private final String viewName = "professor page";
    private final ProfessorPageViewModel professorPageViewModel;

    private final JLabel nameLabel = new JLabel(" ");
    private final JLabel institutionLabel = new JLabel(" ");
    private final JLabel researchAreasLabel = new JLabel(" ");
    private final JLabel errorLabel = new JLabel(" ");
    private final JLabel publicationsMessage = new JLabel(" ");

    private final JPanel publicationsPanel = new JPanel();
    private ProfessorPageController professorPageController;
    private EmailGenerationView emailGenerationView;
    private UserProfileController userProfileController;
    private Supplier<String> usernameSupplier;

    private final JButton homeButton = new JButton("Home");
    private final JButton profileButton = new JButton("My Profile");
    private final JButton generateEmailButton = new JButton("Generate Email");
    private final JButton contactProfButton = new JButton("Contacted Professor");
    private String username;

    /**homeButton
     * Creates the professor page and listens for view model changes.
     *
     * @param professorPageViewModel the view model holding the page's state
     */
    public ProfessorPageView(ProfessorPageViewModel professorPageViewModel, ViewManagerModel viewManagerModel) {
        this.professorPageViewModel = professorPageViewModel;
        this.viewManagerModel = viewManagerModel;
        this.professorPageViewModel.addListener(this);
        homeButton.addActionListener(this);
        contactProfButton.addActionListener(this);
        profileButton.addActionListener(this);
        generateEmailButton.addActionListener(this);

        setLayout(new BorderLayout());
        setPreferredSize(new Dimension(900, 560));
        setBackground(Color.WHITE);

        add(makeHeaderPanel(), BorderLayout.NORTH);
        add(makeContentPanel(), BorderLayout.CENTER);
    }

    /**
     * Makes the navy header containing the professor's name and institution.
     *
     * @return the header panel
     */
    private JPanel makeHeaderPanel() {
        final JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(NAVY);
        panel.setBorder(new EmptyBorder(30, 40, 30, 40));

        nameLabel.setFont(new Font(FONT, Font.BOLD, 28));
        nameLabel.setForeground(Color.WHITE);

        final JPanel navigationPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        navigationPanel.setBackground(NAVY);

        navigationPanel.add(homeButton);
        navigationPanel.add(profileButton);
        navigationPanel.add(generateEmailButton);
        navigationPanel.setAlignmentX(LEFT_ALIGNMENT);
        navigationPanel.add(contactProfButton);

        institutionLabel.setFont(new Font(FONT, Font.PLAIN, 15));
        institutionLabel.setForeground(new Color(0xC3CCE0));

        nameLabel.setAlignmentX(LEFT_ALIGNMENT);
        institutionLabel.setAlignmentX(LEFT_ALIGNMENT);

        panel.add(navigationPanel);
        panel.add(nameLabel);
        panel.add(Box.createVerticalStrut(8));
        panel.add(institutionLabel);
        panel.add(Box.createVerticalStrut(12));
        panel.add(navigationPanel);

        return panel;
    }

    /**
     * Sets the username so we can use it for contacted professor
     * @param username string
     */
    public void setUsername(String username) {
        this.username = username;
    }

    /**
     * Makes the main content area containing research areas and publications.
     *
     * @return the content panel
     */
    private JPanel makeContentPanel() {
        final JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(Color.WHITE);
        panel.setBorder(new EmptyBorder(30, 40, 30, 40));

        final JLabel researchHeading = makeHeading("Research Areas");
        final JLabel publicationsHeading = makeHeading("Publications");

        researchAreasLabel.setFont(new Font(FONT, Font.PLAIN, 14));
        researchAreasLabel.setForeground(GRAY);

        errorLabel.setFont(new Font(FONT, Font.PLAIN, 13));
        errorLabel.setForeground(new Color(0xB91C1C));

        publicationsMessage.setFont(new Font(FONT, Font.PLAIN, 13));
        publicationsMessage.setForeground(GRAY);

        publicationsPanel.setLayout(new BoxLayout(publicationsPanel, BoxLayout.Y_AXIS));
        publicationsPanel.setBackground(Color.WHITE);

        final JScrollPane scrollPane = new JScrollPane(publicationsPanel);
        scrollPane.setBorder(BorderFactory.createLineBorder(LIGHT_GRAY));
        scrollPane.setPreferredSize(new Dimension(700, 220));
        scrollPane.setAlignmentX(LEFT_ALIGNMENT);

        panel.add(researchHeading);
        panel.add(Box.createVerticalStrut(8));
        panel.add(researchAreasLabel);
        panel.add(Box.createVerticalStrut(25));
        panel.add(publicationsHeading);
        panel.add(Box.createVerticalStrut(12));
        panel.add(errorLabel);
        panel.add(publicationsMessage);
        panel.add(scrollPane);

        return panel;
    }

    /**
     * Makes a heading for a section of the page.
     *
     * @param text the heading text
     * @return the heading label
     */
    private JLabel makeHeading(String text) {
        final JLabel label = new JLabel(text);
        label.setFont(new Font(FONT, Font.BOLD, 18));
        label.setForeground(NAVY);
        label.setAlignmentX(LEFT_ALIGNMENT);
        return label;
    }

    /**
     * Makes a panel displaying an individual research paper.
     *
     * @param state
     * @param i
     * @return the publication panel
     */
    private JPanel makePublicationPanel(ProfessorPageState state, int i) {
        ResearchPaper paper = new ResearchPaper(
                state.getPublicationIds().get(i),
                state.getPublicationTitles().get(i),
                state.getPublicationAuthors().get(i),
                state.getPublicationYears().get(i),
                state.getPublicationAbstracts().get(i),
                state.getPublicationUrls().get(i)
        );

        final JPanel panel = new JPanel(new BorderLayout(10, 5));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, LIGHT_GRAY),
                new EmptyBorder(12, 10, 12, 10)));

        final JLabel title = new JLabel(paper.getTitle());
        title.setFont(new Font(FONT, Font.BOLD, 14));
        title.setForeground(NAVY);

        final JLabel year = new JLabel(String.valueOf(paper.getYear()));
        year.setFont(new Font(FONT, Font.PLAIN, 12));
        year.setForeground(GRAY);

        final JPanel details = new JPanel();
        details.setLayout(new BoxLayout(details, BoxLayout.Y_AXIS));
        details.setBackground(Color.WHITE);
        details.add(title);
        details.add(Box.createVerticalStrut(5));
        details.add(year);

        final JButton viewPaperButton = new JButton("View Paper");
        viewPaperButton.setFont(new Font(FONT, Font.BOLD, 12));
        viewPaperButton.setForeground(BLUE);
        viewPaperButton.setContentAreaFilled(false);
        viewPaperButton.setBorderPainted(false);
        viewPaperButton.setFocusPainted(false);
        viewPaperButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        viewPaperButton.addActionListener(evt -> {
            try {
                Desktop.getDesktop().browse(URI.create(paper.getUrl()));
            }
            catch (Exception e) {
                errorLabel.setText("Unable to open this paper.");
            }
        });

        panel.add(details, BorderLayout.CENTER);

        final JButton savePaperButton = new JButton("Save Paper");
        savePaperButton.setFont(new Font(FONT, Font.BOLD, 12));
        savePaperButton.setForeground(BLUE);
        savePaperButton.setBackground(new Color(0xEFF4FF));
        savePaperButton.setOpaque(true);
        savePaperButton.setBorderPainted(false);
        savePaperButton.setFocusPainted(false);
        savePaperButton.setPreferredSize(new Dimension(110, 30));
        savePaperButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        savePaperButton.addActionListener(evt -> savePaper(paper, savePaperButton));

        final JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 0));
        actions.setBackground(Color.WHITE);
        actions.add(viewPaperButton);
        actions.add(savePaperButton);
        panel.add(actions, BorderLayout.EAST);

        return panel;
    }

    private void savePaper(ResearchPaper paper, JButton savePaperButton) {
        final String username = usernameSupplier == null ? null : usernameSupplier.get();
        if (username == null || username.isBlank() || userProfileController == null) {
            errorLabel.setText("Unable to save this paper. Please log in again.");
            return;
        }
        try {
            if (userProfileController.savePaper(
                    username, paper.getId(), paper.getTitle(), paper.getAuthors(),
                    paper.getYear(), paper.getAbstractText(), paper.getUrl())) {
                savePaperButton.setText("Saved");
            }
            else {
                savePaperButton.setText("Already saved");
            }
            savePaperButton.setEnabled(false);
            errorLabel.setText(" ");
        }
        catch (NoSuchElementException exception) {
            errorLabel.setText("No profile found in users.json for " + username + ".");
            savePaperButton.setText("Save failed");
        }
        catch (UncheckedIOException exception) {
            errorLabel.setText("Unable to write saved papers to users.json.");
            savePaperButton.setText("Save failed");
        }
    }

    /**
     * Updates the screen when the view model's state changes.
     */
    @Override
    public void stateChanged() {
        final ProfessorPageState state = professorPageViewModel.getState();

        if (state.getProfessorId() == null) {
            return;
        }

        nameLabel.setText(state.getProfessorName());
        institutionLabel.setText(state.getInstitution());
        researchAreasLabel.setText(String.join(", ", state.getResearchAreas()));

        errorLabel.setText(" ");
        publicationsPanel.removeAll();

        if (state.getError() != null && !state.getError().isBlank()) {
            errorLabel.setText(state.getError());
        }

        if (state.getPublicationTitles() == null || state.getPublicationTitles().isEmpty()) {
            publicationsMessage.setText("No publications found.");
        }
        else {
            publicationsMessage.setText(" ");

            for (int i = 0; i < state.getPublicationTitles().size(); i++) {
                publicationsPanel.add(makePublicationPanel(state, i));
            }
        }

        publicationsPanel.revalidate();
        publicationsPanel.repaint();
        revalidate();
        repaint();
    }

    /**
     * Returns the name used to switch to this view.
     * @return the view name
     */
    public String getViewName() {
        return viewName;
    }

    /**
     * Sets the controller used by this view.
     * @param professorPageController the professor page controller
     */
    public void setProfessorPageController(ProfessorPageController professorPageController) {
        this.professorPageController = professorPageController;
    }

    /**
     * Sets the email-generation popup shown from this professor's page.
     *
     * @param emailGenerationView the popup content panel
     */
    public void setEmailGenerationView(EmailGenerationView emailGenerationView) {
        this.emailGenerationView = emailGenerationView;
    }

    private void openEmailGeneration() {
        if (emailGenerationView == null) {
            errorLabel.setText("Email generation is not available.");
            return;
        }

        final ProfessorPageState state = professorPageViewModel.getState();
        final String professorId = state.getProfessorId();
        final String professorName = state.getProfessorName();

        if (professorId == null || professorId.isBlank()) {
            errorLabel.setText("Select a professor before generating an email.");
            return;
        }
        final String username = usernameSupplier == null ? null : usernameSupplier.get();
        if (username == null || username.isBlank()) {
            errorLabel.setText("Log in before generating an email.");
            return;
        }

        emailGenerationView.loadFor(professorId, username);
        JDialog dialog = new JDialog(
                SwingUtilities.getWindowAncestor(this),
                "Generate an email to " + professorName,
                Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        dialog.setContentPane(emailGenerationView);
        dialog.pack();
        dialog.setMinimumSize(new Dimension(700, 560));
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    /**
     * Sets the profile controller and logged-in user source used to save papers.
     *
     * @param userProfileController controller that persists profile data
     * @param usernameSupplier supplies the currently logged-in username
     */
    public void setUserProfileController(
            UserProfileController userProfileController,
            Supplier<String> usernameSupplier) {
        this.userProfileController = userProfileController;
        this.usernameSupplier = usernameSupplier;
    }

    @Override
    public void actionPerformed(ActionEvent evt) {
        if (evt.getSource() == homeButton) {
            viewManagerModel.setCurrentViewName(RankedProfessorViewModel.VIEW_NAME);
        }
        else if (evt.getSource() == contactProfButton) {
            professorPageController.saveProfessor(
                    username,
                    professorPageViewModel.getState().getProfessorId()
            );
        }
        else if (evt.getSource() == profileButton) {
            viewManagerModel.setCurrentViewName(UserProfileViewModel.VIEW_NAME);
        }
        else if (evt.getSource() == generateEmailButton) {
            openEmailGeneration();
        }
    }
}
