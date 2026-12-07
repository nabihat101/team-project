package use_case.RankedProfessorCase;

/** Presents ranked professor results or an error to the user. */
public interface RankedProfessorOutputBoundary {
  /**
   * Presents successfully ranked professor results.
   *
   * @param outputData ranked professors and selected criteria
   */
  void prepareSuccessView(RankedProfessorOutputData outputData);

  /** Used for "no matches found" and any other failure; the message includes the suggestion. */
  void prepareFailView(String errorMessage);
}
