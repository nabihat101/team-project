package use_case.professor_pages;

import entities.Professor;

/**
 * input data class to pass on input to interactor
 */
public class ProfessorPageInputData {
    private final String id;
    private final String username;
    private final Professor professor;

    /**
     * Initializes the fields
     * @param id - professor id
     */
    public ProfessorPageInputData(String id) {
        this.id = id;
        this.professor = null;
        this.username = null;
    }

    public ProfessorPageInputData(String username, Professor professor) {
        this.professor = professor;
        this.username = username;
        this.id = null;
    }
    /**
     * Gets professor id
     * @return id - professor id
     */
    public String getProfessorId() {
        return id;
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
