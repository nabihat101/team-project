package interface_adapter.userprofile;

import use_case.UserProfile.UserProfileOutputData;

public class UserProfileState {

    private UserProfileOutputData profile;
    private String error;

    public UserProfileOutputData getProfile(){
        return profile;
    }

    public void setProfile(UserProfileOutputData profile){
        this.profile = profile;
    }

    public String getError() {
        return error;
    }

    public void setError(String error) {
        this.error = error;
    }
}
