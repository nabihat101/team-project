package interface_adapter.userprofile;

import java.util.ArrayList;
import java.util.List;

/**
 * Stores profile view state and notifies the view when that state changes.
 */
public class UserProfileViewModel {

    /** Name used to identify the profile view in the view manager. */
    public static final String VIEW_NAME = "My Profile";
    private final List<UserProfileViewModelListener> listeners = new ArrayList<>();
    private UserProfileState state = new UserProfileState();

    /** Returns the current profile state. */
    public UserProfileState getState(){
        return state;
    }

    /**
     * Replaces the current profile state.
     *
     * @param state new state to store
     */
    public void setState(UserProfileState state){
        this.state = state;
    }

    /**
     * Registers a listener to be notified when the state changes.
     *
     * @param listener listener to register
     */
    public void addListener(UserProfileViewModelListener listener){
        listeners.add(listener);
    }

    /** Notifies all registered listeners that the profile state has changed. */
    public void notifyStateChanged(){
        for (UserProfileViewModelListener listener : listeners) {
            listener.stateChanged();
        }
    }
}
