package use_case.UserProfile;

import java.time.LocalDate;

/** Output data for a professor contacted by a user. */
public class ContactedProfessorOutputData {

    private final String name;
    private final String institution;
    private final LocalDate contactedOn;
    private final boolean responded;

    /**
     * Creates output data for a contacted professor.
     *
     * @param name professor's name
     * @param institution professor's institution
     * @param contactedOn date the user contacted the professor
     * @param responded whether the professor has responded
     */
    public ContactedProfessorOutputData(String name, String institution, LocalDate contactedOn,
                                        boolean responded) {
        this.name = name;
        this.institution = institution;
        this.contactedOn = contactedOn;
        this.responded = responded;
    }

    /**
     * Returns the professor's name.
     *
     * @return the professor's name
     */
    public String getName() {
        return name;
    }

    /**
     * Returns the professor's institution.
     *
     * @return the professor's institution
     */
    public String getInstitution() {
        return institution;
    }

    /**
     * Returns the date the user contacted the professor.
     *
     * @return the date the user contacted the professor
     */
    public LocalDate getContactedOn() {
        return contactedOn;
    }

    /**
     * Returns whether the professor has responded.
     *
     * @return true if the professor has responded
     */
    public boolean hasResponded() {
        return responded;
    }
}

