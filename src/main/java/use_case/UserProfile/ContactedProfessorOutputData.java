package use_case.UserProfile;

import java.time.LocalDate;

public class ContactedProfessorOutputData {

    private final String name;
    private final String institution;
    private final LocalDate contactedOn;
    private final boolean responded;

    public ContactedProfessorOutputData(String name, String institution, LocalDate contactedOn,
                                        boolean responded) {
        this.name = name;
        this.institution = institution;
        this.contactedOn = contactedOn;
        this.responded = responded;
    }

    public String getName() {
        return name;
    }

    public String getInstitution() {
        return institution;
    }

    public LocalDate getContactedOn() {
        return contactedOn;
    }

    public boolean hasResponded() {
        return responded;
    }
}
