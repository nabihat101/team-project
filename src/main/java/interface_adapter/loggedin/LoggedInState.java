package interface_adapter.loggedin;

/** Holds the current login view state. */
public class LoggedInState {
  private String username = "";
  private String password = "";
  private String passwordError;

  /**
   * Creates a copy of the given login state.
   *
   * @param copy state whose values should be copied
   */
  public LoggedInState(LoggedInState copy) {
    username = copy.username;
    password = copy.password;
    passwordError = copy.passwordError;
  }

  /** Creates an empty login state. */
  public LoggedInState() {}


  public String getUsername() {
    return username;
  }

  public void setUsername(String username) {
    this.username = username;
  }

  public void setPassword(String password) {
    this.password = password;
  }

  public String getPassword() {
    return password;
  }
}
