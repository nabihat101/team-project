package interface_adapter.professor_pages;

import entities.Professor;
import use_case.professor_pages.ProfessorPageInputBoundary;
import use_case.professor_pages.ProfessorPageInputData;
import use_case.professor_pages.SaveProfessorInputData;

/**
 * Controller for executing functions for use case
 */
public class ProfessorPageController {
    private final ProfessorPageInputBoundary interactor;

    /**
     * Init. all fields
     * @param interactor
     */
    public ProfessorPageController(ProfessorPageInputBoundary interactor) {
        this.interactor = interactor;
    }

    /**
     * executes the use case for creating prof page
     * @param id
     */
    public void execute(String id) {
        ProfessorPageInputData inputData = new ProfessorPageInputData(id);
        interactor.execute(inputData);
    }

    /**
     * saves professor to user's
     * @param professor
     */
    public void saveProfessor(String username, Professor professor) {
        SaveProfessorInputData inputData = new SaveProfessorInputData(username, professor);
        interactor.saveProfessor(inputData);
    }

}
