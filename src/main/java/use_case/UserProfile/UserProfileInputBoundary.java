package use_case.UserProfile;

import java.util.List;

/** Defines the user profile actions available to the input adapter. */
public interface UserProfileInputBoundary {

    /**
     * Loads and presents a user's profile.
     *
     * @param inputData data identifying the user
     */
    void execute (UserProfileInputData inputData);

    /**
     * Updates the response status for a contacted professor and refreshes the profile.
     *
     * @param username user's username
     * @param professorName professor's name
     * @param institution professor's institution
     * @param responded whether the professor has responded
     */
    void updateContactResponseStatus(String username, String professorName,
                                     String institution, boolean responded);

    /**
     * Updates the user's research interests and preferred institutions.
     *
     * @param username user's username
     * @param interests updated research interests
     * @param institutions updated preferred institutions
     */
    void updateUserPreferences(String username, List<String> interests,
                               List<String> institutions);

    /**
     * Removes a saved paper from the user's profile.
     *
     * @param username user's username
     * @param paperId identifier of the paper to remove
     */
    void removeSavedPaper(String username, String paperId);

    /**
     * Saves a paper to the user's profile.
     *
     * @param inputData data describing the user and paper
     * @return {@code true} if the paper was saved; {@code false} if it was already saved
     */
    boolean savePaper(SavePaperInputData inputData);

}
