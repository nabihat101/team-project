package use_case.EmailGeneration;

/** Presents the result or failure of an email generation request. */
public interface EmailGenerationOutputBoundary {

  /**
   * Creates the view for if successfully logged in
   *
   * @param outputData is the object
   */
  void prepareSuccessView(EmailGenerationOutputData outputData);

  /**
   * Creates the view if error occurs during login
   *
   * @param message is the error message
   */
  void prepareFailureView(String message);
}
