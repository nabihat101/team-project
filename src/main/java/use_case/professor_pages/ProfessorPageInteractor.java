package use_case.professor_pages;

import entities.ContactedProfessor;
import entities.Professor;
import entities.User;
import use_case.UserProfile.UserProfileDataAccessInterface;
import java.time.LocalDate;

/**
 * Interactor for use case
 */
public class ProfessorPageInteractor implements ProfessorPageInputBoundary{
    private final ProfessorDataAccessInterface dataAccessObject;
    private final ProfessorPageOutputBoundary presenter;
    private final UserProfileDataAccessInterface userDAO;

    /**
     * Init. all fields
     * @param dataAccessObject
     * @param presenter
     */
    public ProfessorPageInteractor(ProfessorDataAccessInterface dataAccessObject, ProfessorPageOutputBoundary presenter, UserProfileDataAccessInterface userDAO) {
        this.dataAccessObject = dataAccessObject;
        this.presenter = presenter;
        this.userDAO = userDAO;
    }

    /**
     * Executes use case by using the fields
     * @param inputData
     */
    public void execute(ProfessorPageInputData inputData) {
        String professorId = inputData.getProfessorId();

        try {
            Professor professor = dataAccessObject.getProfessorById(professorId);

            if (professor == null) {
                presenter.prepareFailView("Professor Not Found.");
                return;
            }

            ProfessorPageOutputData outputData = new ProfessorPageOutputData(professor);
            presenter.prepareSuccessView(outputData);
        } catch (RuntimeException e){
            presenter.prepareFailView("Unable to retrieve professor information.");
        }

    }

    /**
     * Saves professor to user's contacted professors
     * @param inputData - object
     */
    public void saveProfessor(ProfessorPageInputData inputData) {
        Professor professor = dataAccessObject.getProfessorById(inputData.getProfessorId());
        String username = inputData.getUsername();

        if (professor == null) {
            presenter.prepareFailView("Professor not found.");
            return;
        }

        try {
            User user = userDAO.getUser(username);

            if (user == null) {
                presenter.prepareFailView("User not found.");
                return;
            }

            ContactedProfessor contactedProfessor = new ContactedProfessor(professor, LocalDate.now(), false);
            user.addContactedProfessor(contactedProfessor);
            userDAO.saveContactedProfessor(username, contactedProfessor);

        } catch (RuntimeException e) {
            e.printStackTrace();
            presenter.prepareFailView("Unable to save professor.");
        }
    }
}
