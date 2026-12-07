package use_case.professor_pages;

import entities.Professor;
import entities.ResearchPaper;
import java.util.List;

/** Defines the methods for how we communicate with OpenAlex API to retrieve information */
public interface ProfessorDataAccessInterface {
  /**
   * Finds a professor by identifier.
   *
   * @param professorId professor identifier
   * @return matching professor, or null if not found
   */
  Professor getProfessorById(String professorId);

  /**
   * Returns the publications for a professor.
   *
   * @param professorId professor identifier
   * @return publications associated with the professor
   */
  List<ResearchPaper> getPublications(String professorId);
}
