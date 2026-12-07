package interface_adapter.signup;

import interface_adapter.ViewManagerModel;
import interface_adapter.login.LoginViewModel;
import use_case.signup.SignupOutputBoundary;
import use_case.signup.SignupOutputData;

/** Presenter for the Signup use case. */
public class SignupPresenter implements SignupOutputBoundary {

  private final SignupViewModel signupViewModel;
  private final ViewManagerModel viewManagerModel;

  /**
   * Creates a presenter for signup results and navigation.
   *
   * @param signupViewModel signup state to update
   * @param viewManagerModel manager used to switch application views
   */
  public SignupPresenter(SignupViewModel signupViewModel, ViewManagerModel viewManagerModel) {
    this.signupViewModel = signupViewModel;
    this.viewManagerModel = viewManagerModel;
  }

  @Override
  public void prepareSuccessView(SignupOutputData outputData) {
    final SignupState state = signupViewModel.getState();
    state.setError(null);
    state.setCreatedUsername(outputData.getUsername());
    signupViewModel.setState(state);
    signupViewModel.notifyStateChanged(); // lets the view clear its form

    state.setCreatedUsername(""); // so later updates don't clear it again
    viewManagerModel.setCurrentViewName(LoginViewModel.VIEW_NAME);
  }

  @Override
  public void prepareFailView(String errorMessage) {
    final SignupState state = signupViewModel.getState();
    state.setError(errorMessage);
    signupViewModel.setState(state);
    signupViewModel.notifyStateChanged();
  }

  @Override
  public void switchToLoginView() {
    final SignupState state = signupViewModel.getState();
    state.setError(null);
    signupViewModel.setState(state);
    signupViewModel.notifyStateChanged();
    viewManagerModel.setCurrentViewName(LoginViewModel.VIEW_NAME);
  }
}
