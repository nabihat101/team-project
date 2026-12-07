package interface_adapter.signup;

import java.util.List;
import use_case.signup.SignupInputBoundary;
import use_case.signup.SignupInputData;

/** Controller for the Signup use case. */
public class SignupController {

  private final SignupInputBoundary interactor;

  /**
   * Creates a signup controller backed by the signup interactor.
   *
   * @param interactor signup use case
   */
  public SignupController(SignupInputBoundary interactor) {
    this.interactor = interactor;
  }

  /**
   * Executes the signup use case.
   *
   * @param username the chosen username
   * @param password the chosen password
   * @param repeatPassword the password typed a second time
   * @param topics the ticked research areas (empty list if none, never null)
   * @param locations the ticked locations (empty list if none, never null)
   */
  public void execute(
      String username,
      String password,
      String repeatPassword,
      List<String> topics,
      List<String> locations) {
    interactor.execute(new SignupInputData(username, password, repeatPassword, topics, locations));
  }

  /** Goes back to the login screen. */
  public void switchToLoginView() {
    interactor.switchToLoginView();
  }
}
