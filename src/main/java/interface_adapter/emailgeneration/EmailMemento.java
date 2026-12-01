package interface_adapter.emailgeneration;

/**
 * Immutable snapshot of an email draft.
 */
public final class EmailMemento {
    private final String subject;
    private final String body;

    EmailMemento(String subject, String body) {
        this.subject = subject == null ? "" : subject;
        this.body = body == null ? "" : body;
    }

    /**
     * Return the subject of the email draft in the snapshot.
     * @return the email subject
     */
    String getSubject() {
        return subject;
    }

    /**
     * Return the body of the email draft in the snapshot.
     * @return the email body
     */
    String getBody() {
        return body;
    }
}
