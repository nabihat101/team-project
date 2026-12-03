package use_case.UserProfile;


public interface UserProfileOutputBoundary {

    /**
     *
     * @param outputData
     */
    void prepareSuccessView(UserProfileOutputData outputData);


    /**
     *
     * @param error
     */
    void prepareFailureView(String error);
}
