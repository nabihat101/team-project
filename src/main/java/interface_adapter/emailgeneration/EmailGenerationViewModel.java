package interface_adapter.emailgeneration;

import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.ArrayDeque;

public class EmailGenerationViewModel {
    private final List<EmailGenerationViewModelListener> listeners = new ArrayList<>();
    private final Deque<EmailMemento> undoStack = new ArrayDeque<>();
    private final Deque<EmailMemento> redoStack = new ArrayDeque<>();

    public static final String VIEW_NAME = "email generation";

    private EmailGenerationState state = new EmailGenerationState();

    /**
     * @return the current state of the Email Generation View Model
     */
    public EmailGenerationState getState() {
        return this.state;
    }

    /**
     * Sets the state of the Email Generation View Model
     * @param state the new state to set
     */
    public void setState(EmailGenerationState state) {
        this.state = state;
    }

    /**
     * Adds a listener to the Email Generation View Model
     * @param listener the listener to add
     */
    public void addListener(EmailGenerationViewModelListener listener) {
        listeners.add(listener);
    }

    /**
     * Notifies all listeners that the state of the Email Generation View Model has changed.
     */
    public void notifyStateChanged() {
        for (EmailGenerationViewModelListener listener : listeners) {
            listener.stateChanged();
        }
    }

    /**
     * Saves the current draft before a replacement or edit.
     */
    public void saveDraft() {
        undoStack.push(state.createMemento());
        redoStack.clear();
    }

    /**
     * Updates the draft while preserving the previous draft for undo.
     *
     * @param subject the edited subject
     * @param body the edited body
     */
    public void updateDraft(String subject, String body) {
        undoStack.push(state.createMemento());
        redoStack.clear();
        state.setSubject(subject);
        state.setEmailContent(body);
    }

    /**
     * Restores the previously saved draft.
     */
    public void undo() {
        if (undoStack.isEmpty()) {
            return;
        }

        redoStack.push(state.createMemento());
        state.restore(undoStack.pop());
        notifyStateChanged();
    }

    /**
     * Restores the draft most recently undone.
     */
    public void redo() {
        if (redoStack.isEmpty()) {
            return;
        }

        undoStack.push(state.createMemento());
        state.restore(redoStack.pop());
        notifyStateChanged();
    }

    /**
     * @return whether an undo operation is available
     */
    public boolean canUndo() {
        return !undoStack.isEmpty();
    }

    /**
     * @return whether a redo operation is available
     */
    public boolean canRedo() {
        return !redoStack.isEmpty();
    }
}
