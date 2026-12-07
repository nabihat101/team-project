package use_case.professor_pages;

/** Defines methods to be implemented by presenter */
public interface ProfessorPageOutputBoundary {
  /**
   * Presents successfully loaded professor page data.
   *
   * @param outputData professor page details
   */
  void prepareSuccessView(ProfessorPageOutputData outputData);

  /**
   * Presents a professor page failure.
   *
   * @param error description of the failure
   */
  void prepareFailView(String error);
}
