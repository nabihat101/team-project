package use_case.professor_pages;

import entities.Professor;

/**
 * input data class to pass on input to interactor save professor method
 */
public class SaveProfessorInputData {
    private final String username;
    private final Professor professor;

    /**
     * Initializes the fields
     * @param username
     * @param professor
     */
    public SaveProfessorInputData(String username, Professor professor) {
        this.username = username;
        this.professor = professor;
    }

    /**
     * Gets professor
     * @return Professor - entity
     */
    public Professor getProfessor() {
        return this.professor;
    }

    /**
     * Gets username
     * @return string username
     */
    public String getUsername() {
        return username;
    }
}
