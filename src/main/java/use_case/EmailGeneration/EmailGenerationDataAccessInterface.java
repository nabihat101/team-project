package use_case.EmailGeneration;

import entities.Professor;
import entities.User;
import java.util.List;

/** Provides professor, user, and generated email data to the email use case. */
public interface EmailGenerationDataAccessInterface {

  /**
   * @param professorID the ID of the currently viewed professor
   * @return the corresponding Professor object
   */
  Professor getProfessorByID(String professorID);

  /**
   * @param username the username of the user
   * @return the corresponding User object
   */
  User getUserByUsername(String username);

  /**
   * @param context professor and user information
   * @param instruction instruction for generate an email
   * @return the email subject and body
   */
  List<String> generateEmail(String context, String instruction);
}
