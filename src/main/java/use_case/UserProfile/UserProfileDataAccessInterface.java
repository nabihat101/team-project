package use_case.UserProfile;

import entities.ContactedProfessor;
import entities.ResearchPaper;
import entities.User;

import java.util.List;

/** Defines persistence operations required by the user profile use case. */
public interface UserProfileDataAccessInterface {

    /**
     * Retrieves a user by username.
     *
     * @param username user's username
     * @return the user with the given username, or {@code null} if not found
     */
    User getUser(String username);

    /**
     * Retrieves the user's saved research papers.
     *
     * @param username user's username
     * @return the user's saved papers
     */
    List<ResearchPaper> getSavedPapers(String username);

    /**
     * Retrieves the professors contacted by the user.
     *
     * @param username user's username
     * @return the user's contacted professors
     */
    List<ContactedProfessor> getContactedProfessors(String username);

    /**
     * Replaces the user's saved papers.
     *
     * @param username user's username
     * @param researchPapers papers to save for the user
     */
    void updateSavedPapers(String username, List<ResearchPaper> researchPapers);

    /**
     * Removes a paper from the user's saved papers.
     *
     * @param username user's username
     * @param paperId identifier of the paper to remove
     * @return {@code true} if the paper was removed
     */
    boolean removeSavedPaper(String username, String paperId);

    /**
     * Updates the user's research interests and preferred institutions.
     *
     * @param username user's username
     * @param interests updated research interests
     * @param institutions updated preferred institutions
     * @return {@code true} if the preferences were updated
     */
    boolean updateUserPreferences(String username, List<String> interests, List<String> institutions);

    /**
     * Saves a professor to the user's contacted professors.
     *
     * @param username user's username
     * @param professor professor to add to the user's contacted professors
     */
    void saveContactedProfessor(String username, ContactedProfessor professor);

    /**
     * Updates the response status of a professor contacted by the user.
     *
     * @param username user's username
     * @param professorName professor's name
     * @param institution professor's institution
     * @param responded whether the professor has responded
     * @return the updated contacted professor
     */
    ContactedProfessor updateContactResponseStatus(String username, String professorName,
                                                    String institution, boolean responded);
}
