package use_case.UserProfile;


import java.util.List;

public class UserProfileOutputData {

    private final String username;
    private final List<String> interests;
    private final List<String> institutions;
    private final List<SavedPaperOutputData> savedPapers;
    private final List<ContactedProfessorOutputData> contactedProfessors;

    public UserProfileOutputData(String username, List<String> interests, List<String> institutions,
                                 List<SavedPaperOutputData> savedPapers,
                                 List<ContactedProfessorOutputData> contactedProfessors) {
        this.username = username;
        this.interests = List.copyOf(interests);
        this.institutions = List.copyOf(institutions);
        this.savedPapers = List.copyOf(savedPapers);
        this.contactedProfessors = List.copyOf(contactedProfessors);
    }

    public String getUsername() {
        return username;
    }

    public List<String> getInterests() {
        return interests;
    }

    public List<String> getInstitutions() {
        return institutions;
    }

    public List<SavedPaperOutputData> getSavedPapers() {
        return savedPapers;
    }

    public List<ContactedProfessorOutputData> getContactedProfessors() {
        return contactedProfessors;
    }

}
