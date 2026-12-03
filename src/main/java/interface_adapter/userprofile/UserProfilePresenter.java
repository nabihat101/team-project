package interface_adapter.userprofile;

import use_case.UserProfile.UserProfileOutputBoundary;
import use_case.UserProfile.UserProfileOutputData;

public class UserProfilePresenter implements UserProfileOutputBoundary {

    private final UserProfileViewModel userProfileViewModel;

    public UserProfilePresenter(UserProfileViewModel userProfileViewModel) {
        this.userProfileViewModel = userProfileViewModel;
    }

    /**
     * @param outputData
     */
    @Override
    public void prepareSuccessView(UserProfileOutputData outputData) {
        final UserProfileState state = new UserProfileState();
        state.setProfile(outputData);
        userProfileViewModel.setState(state);
        userProfileViewModel.notifyStateChanged();
    }

    /**
     * @param error
     */
    @Override
    public void prepareFailureView(String error) {
        final UserProfileState state = new UserProfileState();
        state.setError(error);
        userProfileViewModel.setState(state);
        userProfileViewModel.notifyStateChanged();
    }
}
