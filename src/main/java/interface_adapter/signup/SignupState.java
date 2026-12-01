package interface_adapter.signup;

import java.util.ArrayList;
import java.util.List;

/**
 * What the signup screen is currently showing.
 */
public class SignupState {

    private String error;
    private String createdUsername = "";
    private List<String> topicOptions = new ArrayList<>();
    private List<String> locationOptions = new ArrayList<>();

    public String getError() {
        return error;
    }

    public void setError(String error) {
        this.error = error;
    }

    public String getCreatedUsername() {
        return createdUsername;
    }

    public void setCreatedUsername(String createdUsername) {
        this.createdUsername = createdUsername;
    }

    public List<String> getTopicOptions() {
        return topicOptions;
    }

    public void setTopicOptions(List<String> topicOptions) {
        this.topicOptions = topicOptions;
    }

    public List<String> getLocationOptions() {
        return locationOptions;
    }

    public void setLocationOptions(List<String> locationOptions) {
        this.locationOptions = locationOptions;
    }
}