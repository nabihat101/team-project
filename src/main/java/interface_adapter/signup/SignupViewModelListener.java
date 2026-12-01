package interface_adapter.signup;

/**
 * Implemented by views that want to know when the signup state changes.
 */
public interface SignupViewModelListener {
    void stateChanged();
}
