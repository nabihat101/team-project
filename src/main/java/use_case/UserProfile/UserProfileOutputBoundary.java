package use_case.UserProfile;

/** Defines how the user profile use case presents its results. */
public interface UserProfileOutputBoundary {

    /**
     * Presents a successfully loaded or updated profile.
     *
     * @param outputData profile data to present
     */
    void prepareSuccessView(UserProfileOutputData outputData);


    /**
     * Presents a profile operation failure.
     *
     * @param error message describing the failure
     */
    void prepareFailureView(String error);
}
