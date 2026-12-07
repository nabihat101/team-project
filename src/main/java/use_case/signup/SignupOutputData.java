package use_case.signup;

/** Output Data for the Signup Use Case. */
public class SignupOutputData {

  private final String username;

  /**
   * Creates signup output data for the newly registered user.
   *
   * @param username registered account username
   */
  public SignupOutputData(String username) {
    this.username = username;
  }

  public String getUsername() {
    return username;
  }
}
