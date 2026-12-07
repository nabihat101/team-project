package use_case.professor_pages;

/** Defines methods to be used by Prof Pages controller and implemented methods by interactor */
public interface ProfessorPageInputBoundary {
  /**
   * Loads the professor page for the requested professor.
   *
   * @param inputData professor page request
   */
  void execute(ProfessorPageInputData inputData);

  /**
   * Records that the user contacted the requested professor.
   *
   * @param inputData professor contact request
   */
  void saveProfessor(ProfessorPageInputData inputData);
}
