package use_case.professor_pages;

import entities.Professor;

/**
 * Defines methods to be used by Prof Pages controller and implemented methods by interactor
 */
public interface ProfessorPageInputBoundary {
    void execute(ProfessorPageInputData inputData);
    void saveProfessor(SaveProfessorInputData inputData);
}
