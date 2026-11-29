package view;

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
import javax.swing.SwingWorker;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Toolkit;
import java.awt.datatransfer.StringSelection;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.SwingUtilities;

public class EmailGenerationView extends JPanel
        implements EmailGenerationViewModelListener {
    private static final Color NAVY = new Color(0x0F1B2D);
    private static final Color BLUE = new Color(0x1D4ED8);
    private static final Color GRAY = new Color(0x5B667E);
    private static final Color LIGHT_GRAY = new Color(0xC9CFDD);
    private static final Color ERROR_RED = new Color(0xB91C1C);
    private static final String FONT = "SansSerif";

    private final EmailGenerationViewModel viewModel;
    private EmailGenerationController controller;

    private String professorID = "";
    private String username = "";
    private boolean updatingFields;
    private boolean editSessionActive;

    private final JTextField briefField = new JTextField();
    private final JTextField subjectField = new JTextField();
    private final JTextArea bodyArea = new JTextArea();
    private final JPanel generatedEmailPanel = new JPanel();
    private final JLabel statusLabel = new JLabel(" ");
    private final JButton generateButton = new JButton("Generate Email");
    private final JButton copyButton = new JButton("Copy Email");
    private final JButton undoButton = new JButton("Undo");
    private final JButton redoButton = new JButton("Redo");

    public EmailGenerationView(EmailGenerationViewModel viewModel) {
        this.viewModel = viewModel;
        this.viewModel.addListener(this);

        setLayout(new BorderLayout());
        setBackground(new Color(0xF5F7FB));
        setPreferredSize(new Dimension(680, 520));

        add(makeHeader(), BorderLayout.NORTH);
        add(makeContent(), BorderLayout.CENTER);

        generateButton.addActionListener(event -> generate());
        copyButton.addActionListener(event -> copyEmail());
        undoButton.addActionListener(event -> undo());
        redoButton.addActionListener(event -> redo());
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

        return header;
    }

    private JPanel makeContent() {
        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBackground(new Color(0xF5F7FB));
        content.setBorder(BorderFactory.createEmptyBorder(24, 32, 24, 32));

        JLabel briefLabel = makeLabel("Email purpose");
        briefField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        briefField.setAlignmentX(LEFT_ALIGNMENT);

        JLabel subjectLabel = makeLabel("Subject");
        subjectField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        subjectField.setAlignmentX(LEFT_ALIGNMENT);
        subjectField.setEditable(true);
        styleField(briefField);
        styleField(subjectField);

        JLabel bodyLabel = makeLabel("Email body");
        generatedEmailPanel.setLayout(new BoxLayout(generatedEmailPanel, BoxLayout.Y_AXIS));
        generatedEmailPanel.setBackground(new Color(0xF5F7FB));
        generatedEmailPanel.setAlignmentX(LEFT_ALIGNMENT);

        bodyArea.setLineWrap(true);
        bodyArea.setWrapStyleWord(true);
        bodyArea.setFont(new Font(FONT, Font.PLAIN, 14));
        bodyArea.setForeground(NAVY);
        bodyArea.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
        bodyArea.setEditable(true);
        JScrollPane bodyScroll = new JScrollPane(bodyArea);
        bodyScroll.setPreferredSize(new Dimension(700, 220));
        bodyScroll.setMaximumSize(new Dimension(Integer.MAX_VALUE, 220));
        bodyScroll.setAlignmentX(LEFT_ALIGNMENT);
        bodyScroll.setBorder(BorderFactory.createLineBorder(LIGHT_GRAY));

        generatedEmailPanel.add(subjectLabel);
        generatedEmailPanel.add(Box.createVerticalStrut(6));
        generatedEmailPanel.add(subjectField);
        generatedEmailPanel.add(Box.createVerticalStrut(12));
        generatedEmailPanel.add(bodyLabel);
        generatedEmailPanel.add(Box.createVerticalStrut(6));
        generatedEmailPanel.add(bodyScroll);
        generatedEmailPanel.setMaximumSize(new Dimension(
                Integer.MAX_VALUE, generatedEmailPanel.getPreferredSize().height));
        generatedEmailPanel.setVisible(false);

        statusLabel.setForeground(GRAY);
        statusLabel.setFont(new Font(FONT, Font.PLAIN, 13));
        statusLabel.setAlignmentX(LEFT_ALIGNMENT);
        statusLabel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 20));

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        actions.setOpaque(false);
        actions.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        actions.setAlignmentX(LEFT_ALIGNMENT);
        actions.add(generateButton);
        actions.add(copyButton);
        actions.add(undoButton);
        actions.add(redoButton);
        styleButton(generateButton, true);
        styleButton(copyButton, false);
        styleButton(undoButton, false);
        styleButton(redoButton, false);

        content.add(briefLabel);
        content.add(Box.createVerticalStrut(6));
        content.add(briefField);
        content.add(Box.createVerticalStrut(12));
        content.add(generatedEmailPanel);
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
        label.setHorizontalAlignment(JLabel.LEFT);
        label.setMaximumSize(new Dimension(Integer.MAX_VALUE, label.getPreferredSize().height));
        return label;
    }

    private void styleField(JTextField field) {
        field.setFont(new Font(FONT, Font.PLAIN, 14));
        field.setForeground(NAVY);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(LIGHT_GRAY),
                BorderFactory.createEmptyBorder(6, 10, 6, 10)));
    }

    private void styleButton(JButton button, boolean primary) {
        button.setFont(new Font(FONT, Font.BOLD, 13));
        button.setFocusPainted(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        if (primary) {
            button.setBackground(BLUE);
            button.setForeground(Color.WHITE);
            button.setOpaque(true);
            button.setBorderPainted(false);
        }
        else {
            button.setForeground(BLUE);
            button.setContentAreaFilled(false);
            button.setBorderPainted(false);
        }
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
            showStatus("Email generation is not ready.", true);
            return;
        }

        if (professorID.isBlank() || username.isBlank()) {
            showStatus("Professor or user information is missing.", true);
            return;
        }
        if (briefField.getText().isBlank()) {
            showStatus("Please provide a purpose for the email.", true);
            return;
        }

        editSessionActive = false;
        EmailGenerationState state = viewModel.getState();
        state.setLoading(true);
        state.setError(null);
        viewModel.setState(state);
        viewModel.notifyStateChanged();

        final String requestProfessorID = professorID;
        final String requestUsername = username;
        final String brief = briefField.getText().trim();
        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() {
                controller.execute(requestProfessorID, requestUsername, brief);
                return null;
            }

            @Override
            protected void done() {
                generateButton.setEnabled(true);
            }
        }.execute();
    }

    private void copyEmail() {
        String subject = subjectField.getText().trim();
        String body = bodyArea.getText().trim();
        if (subject.isEmpty() && body.isEmpty()) {
            showStatus("There is no email to copy.", true);
            return;
        }

        String text = subject.isEmpty()
                ? body
                : "Subject: " + subject + "\n\n" + body;

        try {
            StringSelection selection = new StringSelection(text);
            Toolkit.getDefaultToolkit().getSystemClipboard()
                    .setContents(selection, selection);
            showStatus("Email copied to clipboard.", false);
        }
        catch (RuntimeException exception) {
            showStatus("Unable to copy the email.", true);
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
        EmailGenerationState state = viewModel.getState();
        state.setError(null);
        state.setLoading(false);
        viewModel.setState(state);
        viewModel.notifyStateChanged();
    }

    @Override
    public void stateChanged() {
        EmailGenerationState state = viewModel.getState();
        final String subject = state.getSubject();
        final String body = state.getEmailContent();
        final String error = state.getError();
        final boolean loading = state.isLoading();
        Runnable update = () -> {
            updatingFields = true;
            subjectField.setText(subject);
            bodyArea.setText(body);
            updatingFields = false;

            if (error != null && !error.isBlank()) {
                showStatus(error, true);
            }
            else if (loading) {
                showStatus("Generating email...", false);
            }
            else if (!body.isBlank()) {
                showStatus("Email ready.", false);
            }
            else {
                statusLabel.setText(" ");
            }
            generateButton.setEnabled(!loading);
            copyButton.setEnabled(!loading
                    && (!subject.isBlank() || !body.isBlank()));
                generatedEmailPanel.setVisible(loading || !subject.isBlank() || !body.isBlank());
                subjectField.setEditable(!loading);
                bodyArea.setEditable(!loading);
            updateHistoryButtons();
                revalidate();
                repaint();
        };
        if (SwingUtilities.isEventDispatchThread()) {
            update.run();
        }
        else {
            SwingUtilities.invokeLater(update);
        }
    }

    private void showStatus(String message, boolean error) {
        statusLabel.setText(message);
        statusLabel.setForeground(error ? ERROR_RED : GRAY);
    }

    private void updateHistoryButtons() {
        undoButton.setEnabled(viewModel.canUndo());
        redoButton.setEnabled(viewModel.canRedo());
    }

    private static final class DraftDocumentListener implements DocumentListener {
        private final Runnable onChange;

        private DraftDocumentListener(Runnable onChange) {
            this.onChange = onChange;
        }

        @Override
        public void insertUpdate(DocumentEvent event) {
            onChange.run();
        }

        @Override
        public void removeUpdate(DocumentEvent event) {
            onChange.run();
        }

        @Override
        public void changedUpdate(DocumentEvent event) {
            onChange.run();
        }
    }
}
