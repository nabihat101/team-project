package interface_adapter.emailgeneration;

import use_case.EmailGeneration.EmailGenerationOutputBoundary;
import use_case.EmailGeneration.EmailGenerationOutputData;

public class EmailGenerationPresenter implements EmailGenerationOutputBoundary {
    private final EmailGenerationViewModel emailGenerationViewModel;

    /**
     * Initializes the presenter with the email generation view model.
     *
     * @param viewModel the email generation view model
     */
    public EmailGenerationPresenter(EmailGenerationViewModel viewModel) {
        this.emailGenerationViewModel = viewModel;
    }

    @Override
    public void prepareSuccessView(EmailGenerationOutputData outputData) {
        EmailGenerationState state = emailGenerationViewModel.getState();

        emailGenerationViewModel.saveDraft();
        state.setSubject(outputData.getSubject());
        state.setEmailContent(outputData.getBody());
        state.setError(null);
        state.setLoading(false);

        emailGenerationViewModel.setState(state);
        emailGenerationViewModel.notifyStateChanged();
    }

    @Override
    public void prepareFailureView(String message) {
        EmailGenerationState state = emailGenerationViewModel.getState();

        state.setError(message);
        state.setLoading(false);

        emailGenerationViewModel.setState(state);
        emailGenerationViewModel.notifyStateChanged();
    }

    /**
     * Marks generation as loading before the interactor begins.
     */
    public void prepareLoadingView() {
        EmailGenerationState state = emailGenerationViewModel.getState();
        state.setLoading(true);
        state.setError(null);

        emailGenerationViewModel.setState(state);
        emailGenerationViewModel.notifyStateChanged();
    }
}
