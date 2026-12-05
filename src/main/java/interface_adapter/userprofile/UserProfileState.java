package interface_adapter.userprofile;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class UserProfileState {

    private String username;
    private List<String> interests = new ArrayList<>();
    private List<String> institutions = new ArrayList<>();
    private final List<String> savedPaperIds = new ArrayList<>();
    private final List<String> savedPaperTitles = new ArrayList<>();
    private final List<List<String>> savedPaperAuthors = new ArrayList<>();
    private final List<Integer> savedPaperYears = new ArrayList<>();
    private final List<String> savedPaperAbstracts = new ArrayList<>();
    private final List<String> savedPaperUrls = new ArrayList<>();
    private final List<String> contactedProfessorNames = new ArrayList<>();
    private final List<String> contactedProfessorInstitutions = new ArrayList<>();
    private final List<LocalDate> contactedProfessorDates = new ArrayList<>();
    private final List<Boolean> contactedProfessorResponses = new ArrayList<>();
    private String error;


    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public List<String> getInterests() {
        return interests;
    }

    public void setInterests(List<String> interests) {
        this.interests = new ArrayList<>(interests);
    }

    public List<String> getInstitutions() {
        return institutions;
    }

    public void setInstitutions(List<String> institutions) {
        this.institutions = new ArrayList<>(institutions);
    }

    void addSavedPaper(String id, String title, List<String> authors, int year,
                       String abstractText, String url) {
        savedPaperIds.add(id);
        savedPaperTitles.add(title);
        savedPaperAuthors.add(new ArrayList<>(authors));
        savedPaperYears.add(year);
        savedPaperAbstracts.add(abstractText);
        savedPaperUrls.add(url);
    }

    public int getSavedPaperCount() {
        return savedPaperIds.size();
    }

    public String getSavedPaperId(int index) {
        return savedPaperIds.get(index);
    }


    public String getSavedPaperTitle(int index) {
        return savedPaperTitles.get(index);
    }

    public List<String> getSavedPaperAuthors(int index) {
        return savedPaperAuthors.get(index);
    }

    public int getSavedPaperYear(int index) {
        return savedPaperYears.get(index);
    }

    public String getSavedPaperAbstractText(int index) {
        return savedPaperAbstracts.get(index);
    }

    public String getSavedPaperUrl(int index) {
        return savedPaperUrls.get(index);
    }

    void addContactedProfessor(String name, String institution, LocalDate contactedOn,
                               boolean responded) {
        contactedProfessorNames.add(name);
        contactedProfessorInstitutions.add(institution);
        contactedProfessorDates.add(contactedOn);
        contactedProfessorResponses.add(responded);
    }

    public int getContactedProfessorCount() {
        return contactedProfessorNames.size();
    }

    public String getContactedProfessorName(int index) {
        return contactedProfessorNames.get(index);
    }

    public String getContactedProfessorInstitution(int index) {
        return contactedProfessorInstitutions.get(index);
    }

    public LocalDate getContactedProfessorContactedOn(int index) {
        return contactedProfessorDates.get(index);
    }

    public boolean hasContactedProfessorResponded(int index) {
        return contactedProfessorResponses.get(index);
    }

    public String getError() {
        return error;
    }

    public void setError(String error) {
        this.error = error;
    }
}



