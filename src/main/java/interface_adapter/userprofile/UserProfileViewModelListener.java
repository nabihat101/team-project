package interface_adapter.userprofile;

/** Receives notifications when the user profile view model changes. */
public interface UserProfileViewModelListener {
    /** Updates the listener in response to a profile state change. */
    void stateChanged();
}
