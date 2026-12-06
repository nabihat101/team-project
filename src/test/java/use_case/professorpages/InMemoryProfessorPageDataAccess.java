package use_case.professorpages;

import entities.Professor;
import entities.ResearchPaper;
import use_case.professor_pages.ProfessorDataAccessInterface;

import java.util.ArrayList;
import java.util.List;

public class InMemoryProfessorPageDataAccess implements ProfessorDataAccessInterface {

    private final List<Professor> professors = new ArrayList<>();

    /**
     * Adds a professor to the list so we can test with it
     * @param professor
     */
    public void add(Professor professor) {
        professors.add(professor);
    }

    /**
     * Gets professor entity by ID
     * @param professorId
     * @return Professor
     */
    @Override
    public Professor getProfessorById(String professorId) {
        for (Professor professor : professors) {
            if (professor.getId().equals(professorId)) {
                return professor;
            }
        }
        return null;
    }

    /**
     * Gets professor publications by ID
     * @param professorId
     * @return list of research paper entities
     */
    @Override
    public List<ResearchPaper>  getPublications(String professorId) {
        Professor professor = getProfessorById(professorId);

        if (professor == null) {
            return new ArrayList<>();
        }

        return professor.getPublications();
    }
}
