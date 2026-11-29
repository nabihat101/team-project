package view;

import interface_adapter.ViewManagerModel;
import interface_adapter.emailgeneration.EmailGenerationController;
import interface_adapter.emailgeneration.EmailGenerationState;
import interface_adapter.emailgeneration.EmailGenerationViewModel;
import interface_adapter.emailgeneration.EmailGenerationViewModelListener;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Toolkit;
import java.awt.datatransfer.StringSelection;

public class EmailGenerationView extends JPanel
        implements EmailGenerationViewModelListener {
    private static final Color NAVY = new Color(0x0F1B2D);
    private static final Color BLUE = new new Color(0x1D4ED8);
    private static final Color GRAY = new Color(0x5B667E);
    private static final Color LIGHT_GRAY = new Color(0xC9CFDD);
    private static final String FONT = "SansSerif";

    private final EmailGenerationViewModel viewModel;
    private final ViewManagerModel viewManagerModel;
    private EmailGenerationController controller;

    private String professorID = "";
    private String username = "";
    private boolean updatingFields;
    private boolean editSessionActive;

    private final JTextField briefField = new JTextField();
    private final JTextField subjectField = new JTextField();
    private final JTextArea bodyArea = new JTextArea();
    private final JLabel statusLabel = new JLabel(" ");
    private final JButton generateButton = new JButton("Generate Email");
    private final JButton copyButton = new JButton("Copy Email");
    private final JButton undoButton = new JButton("Undo");
    private final JButton redoButton = new JButton("Redo");
    private final JButton backButton = new JButton("Back");

    public EmailGenerationView(EmailGenerationViewModel viewModel,
                               ViewManagerModel viewManagerModel) {
        this.viewModel = viewModel;
        this.viewManagerModel = viewManagerModel;
        this.viewModel.addListener(this);

        setLayout(new BorderLayout());
        setBackground(Color.WHITE);
        setPreferredSize(new Dimension(900, 560));

        add(makeHeader(), BorderLayout.NORTH);
        add(makeContent(), BorderLayout.CENTER);

        generateButton.addActionListener(event -> generate());
        copyButton.addActionListener(event -> copyEmail());
        undoButton.addActionListener(event -> undo());
        redoButton.addActionListener(event -> redo());
        backButton.addActionListener(event ->
                viewManagerModel.setCurrentViewName("professor page"));

        installEditListeners();
        stateChanged();
    }

    private JPanel makeHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(NAVY);
        header.setBorder(BorderFactory.createEmptyBorder(20, 32, 20, 32));

        JLabel title = new JLabel("Generate Email");
        title.setFont(new Font(FONT, Font.BOLD, 24));
        title.setForeground(Color.WHITE);
        header.add(title, BorderLayout.WEST);

        JPanel navigation = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        navigation.setOpaque(false);
        navigation.add(backButton);
        header.add(navigation, BorderLayout.EAST);
        return header;
    }

    private JPanel makeContent() {
        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBackground(Color.WHITE);
        content.setBorder(BorderFactory.createEmptyBorder(24, 32, 24, 32));

        JLabel briefLabel = makeLabel("Email purpose");
        briefField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));

        JLabel subjectLabel = makeLabel("Subject");
        subjectField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        subjectField.setEditable(true);

        JLabel bodyLabel = makeLabel("Email body");
        bodyArea.setLineWrap(true);
        bodyArea.setWrapStyleWord(true);
        bodyArea.setFont(new Font(FONT, Font.PLAIN, 14));
        bodyArea.setEditable(true);
        JScrollPane bodyScroll = new JScrollPane(bodyArea);
        bodyScroll.setPreferredSize(new Dimension(700, 220));
        bodyScroll.setMaximumSize(new Dimension(Integer.MAX_VALUE, 220));

        statusLabel.setForeground(GRAY);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        actions.setOpaque(false);
        actions.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        actions.add(generateButton);
        actions.add(copyButton);
        actions.add(undoButton);
        actions.add(redoButton);

        content.add(briefLabel);
        content.add(Box.createVerticalStrut(6));
        content.add(briefField);
        content.add(Box.createVerticalStrut(12));
        content.add(subjectLabel);
        content.add(Box.createVerticalStrut(6));
        content.add(subjectField);
        content.add(Box.createVerticalStrut(12));
        content.add(bodyLabel);
        content.add(Box.createVerticalStrut(6));
        content.add(bodyScroll);
        content.add(Box.createVerticalStrut(10));
        content.add(statusLabel);
        content.add(Box.createVerticalStrut(10));
        content.add(actions);
        return content;
    }

    private JLabel makeLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font(FONT, Font.BOLD, 12));
        label.setForeground(GRAY);
        label.setAlignmentX(LEFT_ALIGNMENT);
        return label;
    }

    private void installEditListeners() {
        subjectField.getDocument().addDocumentListener(
                new DraftDocumentListener(() -> syncDraft()));
        bodyArea.getDocument().addDocumentListener(
                new DraftDocumentListener(() -> syncDraft()));
    }

    private void syncDraft() {
        if (updatingFields) {
            return;
        }

        if (!editSessionActive) {
            viewModel.saveDraft();
            editSessionActive = true;
        }

        EmailGenerationState state = viewModel.getState();
        state.setSubject(subjectField.getText());
        state.setEmailContent(bodyArea.getText());
        state.setError(null);
        viewModel.setState(state);
        updateHistoryButtons();
    }

    private void generate() {
        if (controller == null) {
            statusLabel.setText("Email generation is not ready.");
            return;
        }

        if (professorID.isBlank() || username.isBlank()) {
            statusLabel.setText("Professor or user information is missing.");
            return;
        }

        editSessionActive = false;
        controller.execute(professorID, username, briefField.getText());
    }

    private void copyEmail() {
        String subject = subjectField.getText().trim();
        String body = bodyArea.getText().trim();
        if (subject.isEmpty() && body.isEmpty()) {
            statusLabel.setText("There is no email to copy.");
            return;
        }

        String text = subject.isEmpty()
                ? body
                : "Subject: " + subject + "\n\n" + body;

        try {
            StringSelection selection = new StringSelection(text);
            Toolkit.getDefaultToolkit().getSystemClipboard()
                    .setContents(selection, selection);
            statusLabel.setText("Email copied to clipboard.");
        }
        catch (RuntimeException exception) {
            statusLabel.setText("Unable to copy the email.");
        }
    }

    private void undo() {
        editSessionActive = false;
        viewModel.undo();
    }

    private void redo() {
        editSessionActive = false;
        viewModel.redo();
    }

    public void setEmailGenerationController(
            EmailGenerationController emailGenerationController) {
        this.controller = emailGenerationController;
    }

    public void loadFor(String professorID, String username) {
        this.professorID = professorID == null ? "" : professorID;
        this.username = username == null ? "" : username;
    }

    public String getViewName() {
        return EmailGenerationViewModel.VIEW_NAME;
    }

    @Override
    public void stateChanged() {
        EmailGenerationState state = viewModel.getState();
        updatingFields = true;
        SwingUtilities.invokeLater(() -> {
            subjectField.setText(state.getSubject());
            bodyArea.setText(state.getEmailContent());
            if (state.getError() != null && !state.getError().isBlank()) {
                statusLabel.setText(state.getError());
            }
            else if (state.isLoading()) {
                statusLabel.setText("Generating email...");
            }
            else if (!state.getEmailContent().isBlank()) {
                statusLabel.setText("Email ready.");
            }
            else {
                statusLabel.setText(" ");
            }
            generateButton.setEnabled(!state.isLoading());
            copyButton.setEnabled(!state.isLoading());
            updateHistoryButtons();
            updatingFields = false;
        });
    }

    private void updateHistoryButtons() {
        undoButton.setEnabled(viewModel.canUndo());
        redoButton.setEnabled(viewModel.canRedo());
    }
}
