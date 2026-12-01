package interface_adapter.emailgeneration;

public class EmailGenerationState {
    private String subject = "";
    private String emailContent = "";
    private String error = null;
    private boolean loading = false;

    /**
     * @return the subject of the email
     */
    public String getSubject() {
        return subject;
    }

    /**
     * @param subject the subject of the email
     */
    public void setSubject(String subject) {
        this.subject = subject == null ? "" : subject;
    }

    /**
     *
     * @return the content of the email
     */
    public String getEmailContent() {
        return emailContent;
    }

    /**
     *
     * @return the error message
     */
    public String getError() {
        return error;
    }

    /**
     *
     * @param emailContent the content of the email
     */
    public void setEmailContent(String emailContent) {
        this.emailContent = emailContent == null ? "" : emailContent;
    }

    /**
     * @return whether email generation is in progress
     */
    public boolean isLoading() {
        return loading;
    }

    /**
     * @param loading whether email generation is in progress
     */
    public void setLoading(boolean loading) {
        this.loading = loading;
    }

    /**
     *
     * @param error the error message
     */
    public void setError(String error) {
        this.error = error;
    }

    /**
     * Creates an immutable snapshot of this draft.
     *
     * @return the draft memento
     */
    public EmailMemento createMemento() {
        return new EmailMemento(subject, emailContent);
    }

    /**
     * Restores this draft from a memento.
     *
     * @param memento the snapshot to restore
     */
    public void restore(EmailMemento memento) {
        if (memento == null) {
            return;
        }
        this.subject = memento.getSubject();
        this.emailContent = memento.getBody();
        this.error = null;
    }
}
