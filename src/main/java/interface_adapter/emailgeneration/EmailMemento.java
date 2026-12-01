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

    String getSubject() {
        return subject;
    }

    String getBody() {
        return body;
    }
}
