package interface_adapter.userprofile;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Holds the display-ready data for the user profile view.
 */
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


    /** Returns the profile owner's username. */
    public String getUsername() {
        return username;
    }

    /**
     * Sets the profile owner's username.
     *
     * @param username profile owner's username
     */
    public void setUsername(String username) {
        this.username = username;
    }

    /** Returns the user's research interests. */
    public List<String> getInterests() {
        return interests;
    }

    /**
     * Replaces the user's research interests with a defensive copy.
     *
     * @param interests research interests to store
     */
    public void setInterests(List<String> interests) {
        this.interests = new ArrayList<>(interests);
    }

    /** Returns the user's preferred institutions. */
    public List<String> getInstitutions() {
        return institutions;
    }

    /**
     * Replaces the user's preferred institutions with a defensive copy.
     *
     * @param institutions preferred institutions to store
     */
    public void setInstitutions(List<String> institutions) {
        this.institutions = new ArrayList<>(institutions);
    }

    /**
     * Adds the details of a saved paper to the state.
     *
     * @param id paper identifier
     * @param title paper title
     * @param authors paper authors
     * @param year publication year
     * @param abstractText paper abstract
     * @param url paper URL
     */
    void addSavedPaper(String id, String title, List<String> authors, int year,
                       String abstractText, String url) {
        savedPaperIds.add(id);
        savedPaperTitles.add(title);
        savedPaperAuthors.add(new ArrayList<>(authors));
        savedPaperYears.add(year);
        savedPaperAbstracts.add(abstractText);
        savedPaperUrls.add(url);
    }

    /** Returns the number of saved papers in the state. */
    public int getSavedPaperCount() {
        return savedPaperIds.size();
    }

    /**
     * Returns the identifier of the saved paper at the given index.
     *
     * @param index zero-based paper index
     * @return paper identifier
     */
    public String getSavedPaperId(int index) {
        return savedPaperIds.get(index);
    }

    /**
     * Returns the title of the saved paper at the given index.
     *
     * @param index zero-based paper index
     * @return paper title
     */
    public String getSavedPaperTitle(int index) {
        return savedPaperTitles.get(index);
    }

    /**
     * Returns the authors of the saved paper at the given index.
     *
     * @param index zero-based paper index
     * @return paper authors
     */
    public List<String> getSavedPaperAuthors(int index) {
        return savedPaperAuthors.get(index);
    }

    /**
     * Returns the publication year of the saved paper at the given index.
     *
     * @param index zero-based paper index
     * @return publication year
     */
    public int getSavedPaperYear(int index) {
        return savedPaperYears.get(index);
    }

    /**
     * Returns the abstract of the saved paper at the given index.
     *
     * @param index zero-based paper index
     * @return paper abstract
     */
    public String getSavedPaperAbstractText(int index) {
        return savedPaperAbstracts.get(index);
    }

    /**
     * Returns the URL of the saved paper at the given index.
     *
     * @param index zero-based paper index
     * @return paper URL
     */
    public String getSavedPaperUrl(int index) {
        return savedPaperUrls.get(index);
    }

    /**
     * Adds a contacted professor's details to the state.
     *
     * @param name professor's name
     * @param institution professor's institution
     * @param contactedOn date the user contacted the professor
     * @param responded whether the professor has responded
     */
    void addContactedProfessor(String name, String institution, LocalDate contactedOn,
                               boolean responded) {
        contactedProfessorNames.add(name);
        contactedProfessorInstitutions.add(institution);
        contactedProfessorDates.add(contactedOn);
        contactedProfessorResponses.add(responded);
    }

    /** Returns the number of contacted professors in the state. */
    public int getContactedProfessorCount() {
        return contactedProfessorNames.size();
    }

    /**
     * Returns the name of the contacted professor at the given index.
     *
     * @param index zero-based professor index
     * @return professor's name
     */
    public String getContactedProfessorName(int index) {
        return contactedProfessorNames.get(index);
    }

    /**
     * Returns the institution of the contacted professor at the given index.
     *
     * @param index zero-based professor index
     * @return professor's institution
     */
    public String getContactedProfessorInstitution(int index) {
        return contactedProfessorInstitutions.get(index);
    }

    /**
     * Returns the contact date of the professor at the given index.
     *
     * @param index zero-based professor index
     * @return date the user contacted the professor
     */
    public LocalDate getContactedProfessorContactedOn(int index) {
        return contactedProfessorDates.get(index);
    }

    /**
     * Returns whether the contacted professor at the given index has responded.
     *
     * @param index zero-based professor index
     * @return {@code true} if the professor responded
     */
    public boolean hasContactedProfessorResponded(int index) {
        return contactedProfessorResponses.get(index);
    }

    /** Returns the current profile error message, or {@code null} if there is none. */
    public String getError() {
        return error;
    }

    /**
     * Sets the profile error message.
     *
     * @param error message to display, or {@code null} when there is no error
     */
    public void setError(String error) {
        this.error = error;
    }
}


