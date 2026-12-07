package interface_adapter.userprofile;

import use_case.UserProfile.UserProfileOutputBoundary;
import use_case.UserProfile.UserProfileOutputData;
import use_case.UserProfile.ContactedProfessorOutputData;
import use_case.UserProfile.SavedPaperOutputData;

/**
 * Converts user profile use case results into view model state.
 */
public class UserProfilePresenter implements UserProfileOutputBoundary {

    private final UserProfileViewModel userProfileViewModel;

    /**
     * Creates a presenter that updates the given view model.
     *
     * @param userProfileViewModel view model to update
     */
    public UserProfilePresenter(UserProfileViewModel userProfileViewModel) {
        this.userProfileViewModel = userProfileViewModel;
    }

    /**
     * Builds and publishes the state for a successfully loaded profile.
     *
     * @param outputData profile data produced by the use case
     */
    @Override
    public void prepareSuccessView(UserProfileOutputData outputData) {
        final UserProfileState state = new UserProfileState();
        state.setUsername(outputData.getUsername());
        state.setInterests(outputData.getInterests());
        state.setInstitutions(outputData.getInstitutions());
        for (SavedPaperOutputData paper : outputData.getSavedPapers()) {
            state.addSavedPaper(paper.getId(), paper.getTitle(), paper.getAuthors(),
                    paper.getYear(), paper.getAbstractText(), paper.getUrl());
        }
        for (ContactedProfessorOutputData professor : outputData.getContactedProfessors()) {
            state.addContactedProfessor(professor.getName(), professor.getInstitution(),
                    professor.getContactedOn(), professor.hasResponded());
        }
        state.setError(null);
        userProfileViewModel.setState(state);
        userProfileViewModel.notifyStateChanged();
    }

    /**
     * Builds and publishes a state containing the failure message.
     *
     * @param error message describing the failure
     */
    @Override
    public void prepareFailureView(String error) {
        final UserProfileState state = new UserProfileState();
        state.setError(error);
        userProfileViewModel.setState(state);
        userProfileViewModel.notifyStateChanged();
    }
}
