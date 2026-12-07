package interface_adapter.loggedin;

/** Receives notifications when the login state changes. */
public interface LoggedInViewModelListener {

  /** The logged-in state was updated. */
  void stateChanged();

  /** A password change attempt occurred. */
  void passwordChanged();
}
