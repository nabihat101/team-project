package use_case.UserProfile;


import java.util.List;

/** Immutable output data containing the information shown on a user's profile. */
public class UserProfileOutputData {

    private final String username;
    private final List<String> interests;
    private final List<String> institutions;
    private final List<SavedPaperOutputData> savedPapers;
    private final List<ContactedProfessorOutputData> contactedProfessors;

    /**
     * Creates output data for a user's profile.
     *
     * @param username profile owner's username
     * @param interests user's research interests
     * @param institutions user's preferred institutions
     * @param savedPapers user's saved papers
     * @param contactedProfessors professors contacted by the user
     */
    public UserProfileOutputData(String username, List<String> interests, List<String> institutions,
                                 List<SavedPaperOutputData> savedPapers,
                                 List<ContactedProfessorOutputData> contactedProfessors) {
        this.username = username;
        this.interests = List.copyOf(interests);
        this.institutions = List.copyOf(institutions);
        this.savedPapers = List.copyOf(savedPapers);
        this.contactedProfessors = List.copyOf(contactedProfessors);
    }

    /** Returns the profile owner's username. */
    public String getUsername() {
        return username;
    }

    /** Returns the user's research interests. */
    public List<String> getInterests() {
        return interests;
    }

    /** Returns the user's preferred institutions. */
    public List<String> getInstitutions() {
        return institutions;
    }

    /** Returns the user's saved papers. */
    public List<SavedPaperOutputData> getSavedPapers() {
        return savedPapers;
    }

    /** Returns the professors contacted by the user. */
    public List<ContactedProfessorOutputData> getContactedProfessors() {
        return contactedProfessors;
    }

}
