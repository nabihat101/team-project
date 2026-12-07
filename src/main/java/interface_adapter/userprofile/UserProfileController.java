package interface_adapter.userprofile;

import use_case.UserProfile.SavePaperInputData;
import use_case.UserProfile.UserProfileInputBoundary;
import use_case.UserProfile.UserProfileInputData;

import java.util.List;

/**
 * Translates user profile view actions into use case requests.
 */
public class UserProfileController {

    private final UserProfileInputBoundary userProfileInteractor;

    /**
     * Creates a controller for the user profile use case.
     *
     * @param userProfileInteractor boundary handling profile requests
     */
    public UserProfileController(UserProfileInputBoundary userProfileInteractor){

        this.userProfileInteractor = userProfileInteractor;

    }

    /**
     * Requests the profile for the specified user.
     *
     * @param username the user whose profile should be loaded
     */
    public void execute(String username){

        userProfileInteractor.execute(new UserProfileInputData(username));
    }

    /**
     * Updates whether a contacted professor has responded.
     *
     * @param username the user who contacted the professor
     * @param professorName the professor's name
     * @param institution the professor's institution
     * @param responded whether the professor has responded
     */
    public void updateContactResponseStatus(String username, String professorName,
                                            String institution, boolean responded) {
        userProfileInteractor.updateContactResponseStatus(username, professorName, institution,
                responded);
    }

    /**
     * Updates the user's research interests and preferred institutions.
     *
     * @param username the user whose preferences are updated
     * @param interests the user's research interests
     * @param institutions the user's preferred institutions
     */
    public void updateUserPreferences(String username, List<String> interests,
                                      List<String> institutions) {
        userProfileInteractor.updateUserPreferences(username, interests, institutions);
    }

    /**
     * Removes a saved paper from a user's profile.
     *
     * @param username the user's username
     * @param paperId ID of the paper to remove
     */
    public void removeSavedPaper(String username, String paperId) {
        userProfileInteractor.removeSavedPaper(username, paperId);
    }

    /**
     * Saves a paper to a user's profile.
     *
     * @param username the user's username
     * @param paperId the paper's identifier
     * @param title the paper's title
     * @param authors the paper's authors
     * @param year the paper's publication year
     * @param abstractText the paper's abstract
     * @param url the paper's URL
     * @return {@code true} if the paper was saved; {@code false} if it was already saved
     */
    public boolean savePaper(String username, String paperId, String title, List<String> authors,
                             int year, String abstractText, String url) {
        return userProfileInteractor.savePaper(new SavePaperInputData(
                username, paperId, title, authors, year, abstractText, url));
    }
}
