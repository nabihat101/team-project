package use_case.userprofile;

import entities.ContactedProfessor;
import entities.ResearchPaper;
import entities.User;
import use_case.UserProfile.UserProfileDataAccessInterface;

import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;

/**
 * In-memory implementation of the user profile data access interface used by tests.
 */
final class InMemoryUserProfileDataAccess implements UserProfileDataAccessInterface {

    private final String username;
    private List<String> interests = new ArrayList<>(List.of("Machine Learning"));
    private List<String> institutions = new ArrayList<>(List.of("University of Toronto"));
    private final List<ResearchPaper> savedPapers = new ArrayList<>();
    private final List<ContactedProfessor> contactedProfessors = new ArrayList<>();

    /**
     * Creates an in-memory profile DAO for the given username.
     *
     * @param username the username managed by this test DAO
     */
    InMemoryUserProfileDataAccess(String username) {
        this.username = username;
    }

    /**
     * Adds a saved paper to the test user's profile.
     *
     * @param paper the paper to add
     */
    void addSavedPaper(ResearchPaper paper) {
        savedPapers.add(paper);
    }

    /**
     * Adds a contacted professor to the test user's profile.
     *
     * @param professor the professor to add
     */
    void addContactedProfessor(ContactedProfessor professor) {
        contactedProfessors.add(professor);
    }

    /**
     * Returns the test user's profile when the requested username matches.
     *
     * @param username the username to look up
     * @return the matching user, or {@code null} if the username does not match
     */
    @Override
    public User getUser(String username) {
        if (!this.username.equals(username)) {
            return null;
        }
        User user = new User(username, "password", interests, institutions);
        user.setSavedPapers(savedPapers);
        user.setContactedProfessors(contactedProfessors);
        return user;
    }

    /**
     * Returns a copy of the test user's saved papers.
     *
     * @param username the username whose saved papers are requested
     * @return the saved papers
     */
    @Override
    public List<ResearchPaper> getSavedPapers(String username) {
        return new ArrayList<>(savedPapers);
    }

    /**
     * Returns a copy of the test user's contacted professors.
     *
     * @param username the username whose contacted professors are requested
     * @return the contacted professors
     */
    @Override
    public List<ContactedProfessor> getContactedProfessors(String username) {
        return new ArrayList<>(contactedProfessors);
    }

    /**
     * Replaces the test user's saved papers.
     *
     * @param username the username whose saved papers are updated
     * @param papers the replacement saved papers
     */
    @Override
    public void updateSavedPapers(String username, List<ResearchPaper> papers) {
        savedPapers.clear();
        savedPapers.addAll(papers);
    }

    /**
     * Removes a saved paper when its ID matches.
     *
     * @param username the username whose saved paper is removed
     * @param paperId the ID of the saved paper to remove
     * @return {@code true} if a paper was removed
     */
    @Override
    public boolean removeSavedPaper(String username, String paperId) {
        return savedPapers.removeIf(paper -> paper.getId().equals(paperId));
    }

    /**
     * Updates the test user's interests and institutions.
     *
     * @param username the username whose preferences are updated
     * @param updatedInterests the new interests
     * @param updatedInstitutions the new institutions
     * @return {@code true} if the username matches
     */
    @Override
    public boolean updateUserPreferences(String username, List<String> updatedInterests,
                                         List<String> updatedInstitutions) {
        if (!this.username.equals(username)) {
            return false;
        }
        interests = new ArrayList<>(updatedInterests);
        institutions = new ArrayList<>(updatedInstitutions);
        return true;
    }

    /**
     * Adds a contacted professor if the test user does not already have that professor.
     *
     * @param username the username whose contacted professors are updated
     * @param professor the professor to add
     * @throws NoSuchElementException if the username does not match the test user
     */
    @Override
    public void saveContactedProfessor(String username, ContactedProfessor professor) {
        if (!this.username.equals(username)) {
            throw new NoSuchElementException("User not found: " + username);
        }
        for (ContactedProfessor contactedProfessor : contactedProfessors) {
            if (contactedProfessor.getId().equals(professor.getId())) {
                return;
            }
        }
        contactedProfessors.add(professor);
    }

    /**
     * Updates a contacted professor's response status.
     *
     * @param username the username whose contacted professor is updated
     * @param name the professor's name
     * @param institution the professor's institution
     * @param responded whether the professor responded
     * @return the updated contacted professor
     * @throws NoSuchElementException if no matching contacted professor exists
     */
    @Override
    public ContactedProfessor updateContactResponseStatus(String username, String name,
                                                           String institution,
                                                           boolean responded) {
        for (int i = 0; i < contactedProfessors.size(); i++) {
            ContactedProfessor professor = contactedProfessors.get(i);
            if (professor.getName().equals(name)
                    && professor.getInstitution().equals(institution)) {
                ContactedProfessor updated = new ContactedProfessor(
                        professor.getId(), professor.getName(), professor.getInstitution(),
                        professor.getResearchAreas(), professor.getPublications(),
                        professor.getContactedOn(), responded);
                contactedProfessors.set(i, updated);
                return updated;
            }
        }
        throw new NoSuchElementException("Contacted professor not found: " + name);
    }
}
