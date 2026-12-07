package use_case.UserProfile;

/** Input data identifying the user whose profile should be loaded. */
public class UserProfileInputData {
    private final String username;

    /**
     * Creates profile request data for a user.
     *
     * @param username the user's username
     */
    public UserProfileInputData(String username) {
        this.username = username;
    }

    /**
     * Returns the user's username.
     *
     * @return the user's username
     */
    public String getUsername() {
        return username;
    }

}
