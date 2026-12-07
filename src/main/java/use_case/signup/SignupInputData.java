package use_case.signup;

import java.util.List;

/** The Input Data for the Signup Use Case. */
public class SignupInputData {

  private final String username;
  private final String password;
  private final String repeatPassword;
  private final List<String> topics;
  private final List<String> locations;

  /**
   * Creates signup input data from the submitted account details and preferences.
   *
   * @param username desired account username
   * @param password desired account password
   * @param repeatPassword password confirmation
   * @param topics selected research topics
   * @param locations selected institution preferences
   */
  public SignupInputData(
      String username,
      String password,
      String repeatPassword,
      List<String> topics,
      List<String> locations) {
    this.username = username;
    this.password = password;
    this.repeatPassword = repeatPassword;
    this.topics = topics;
    this.locations = locations;
  }

  String getUsername() {
    return username;
  }

  String getPassword() {
    return password;
  }

  List<String> getTopics() {
    return topics;
  }

  List<String> getLocations() {
    return locations;
  }

  public String getRepeatPassword() {
    return repeatPassword;
  }
}
