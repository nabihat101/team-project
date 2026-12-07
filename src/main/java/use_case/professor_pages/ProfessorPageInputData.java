package use_case.professor_pages;

/** input data class to pass on input to interactor */
public class ProfessorPageInputData {
  private final String id;
  private final String username;

  /**
   * Initializes the fields
   *
   * @param id - professor id
   */
  public ProfessorPageInputData(String id) {
    this.id = id;
    this.username = null;
  }

  /**
   * Creates input data for a professor page request.
   *
   * @param username user making the request
   * @param id professor identifier
   */
  public ProfessorPageInputData(String username, String id) {
    this.username = username;
    this.id = id;
  }

  /**
   * Gets professor id
   *
   * @return id - professor id
   */
  public String getProfessorId() {
    return id;
  }

  /**
   * Gets username
   *
   * @return string username
   */
  public String getUsername() {
    return username;
  }
}
