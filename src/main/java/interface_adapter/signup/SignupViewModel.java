package interface_adapter.signup;

import java.util.ArrayList;
import java.util.List;

/** Stores the signup state and notifies the view when it changes. */
public class SignupViewModel {

  public static final String VIEW_NAME = "sign up";

  private SignupState state = new SignupState();
  private final List<SignupViewModelListener> listeners = new ArrayList<>();

  public SignupState getState() {
    return state;
  }

  public void setState(SignupState state) {
    this.state = state;
  }

  /**
   * Registers a listener for changes to signup state.
   *
   * @param listener listener to register
   */
  public void addListener(SignupViewModelListener listener) {
    listeners.add(listener);
  }

  /** Tells listeners that the state changed. */
  public void notifyStateChanged() {
    for (SignupViewModelListener listener : listeners) {
      listener.stateChanged();
    }
  }
}
