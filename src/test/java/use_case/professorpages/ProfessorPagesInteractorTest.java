package use_case.professorpages;
import entities.ContactedProfessor;
import entities.Professor;
import entities.User;
import entities.UserFactory;
import org.junit.jupiter.api.Test;
import use_case.LoginUseCase.LoginInputBoundary;
import use_case.LoginUseCase.LoginInputData;
import use_case.LoginUseCase.LoginInteractor;
import use_case.LoginUseCase.LoginOutputBoundary;
import use_case.UserProfile.UserProfileDataAccessInterface;
import use_case.professor_pages.*;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class ProfessorPagesInteractorTest {

    private final String username = "Nab";
    private Professor createProfessor() {
        return new Professor(
                "123",
                "Dr. Smith",
                "University of Toronto",
                Arrays.asList("Computer Science"),
                new ArrayList<>()
        );
    }

    private User createUser() {
        return new User(
                "Nab",
                "password",
                Arrays.asList("Computer Science"),
                Arrays.asList("University of Toronto")
        );
    }


    @Test
    void successProfessorFound() {
        ProfessorPageInputData inputData = new ProfessorPageInputData("123");

        Professor professor = createProfessor();
        InMemoryProfessorPageDataAccess professorDAO = new InMemoryProfessorPageDataAccess();
        InMemoryUserProfileDataAccessObject userDAO = new InMemoryUserProfileDataAccessObject();

        professorDAO.add(professor);

        // This creates a successPresenter that tests whether the test case is as we expect.
        ProfessorPageOutputBoundary successPresenter = new ProfessorPageOutputBoundary() {
            @Override
            public void prepareSuccessView(ProfessorPageOutputData outputData) {
                assertEquals(professor, outputData.getProfessor());
            }

            @Override
            public void prepareFailView(String error) {
                fail("Use case failure is unexpected.");
            }
        };

        System.out.println(professorDAO.getProfessorById("123"));
        ProfessorPageInputBoundary interactor = new ProfessorPageInteractor(professorDAO, successPresenter, userDAO);
        interactor.execute(inputData);
    }

    @Test
    void failureProfessorNotFound() {
        ProfessorPageInputData inputData = new ProfessorPageInputData("123");

        InMemoryProfessorPageDataAccess professorDAO = new InMemoryProfessorPageDataAccess();
        InMemoryUserProfileDataAccessObject userDAO = new InMemoryUserProfileDataAccessObject();

        // This creates a presenter that tests whether the test case is as we expect.
        ProfessorPageOutputBoundary presenter = new ProfessorPageOutputBoundary() {
            @Override
            public void prepareSuccessView(ProfessorPageOutputData outputData) {
                fail("Professor should not have been found.");
            }

            @Override
            public void prepareFailView(String error) {
                assertEquals("Professor Not Found.", error);
            }
        };

        ProfessorPageInputBoundary interactor = new ProfessorPageInteractor(professorDAO, presenter, userDAO);
        interactor.execute(inputData);
    }

    @Test
    void saveProfessor() {
        Professor professor = createProfessor();
        User user = createUser();
        InMemoryProfessorPageDataAccess professorDAO = new InMemoryProfessorPageDataAccess();
        InMemoryUserProfileDataAccessObject userDAO = new InMemoryUserProfileDataAccessObject();
        String username = user.getUsername();
        userDAO.add(user);

        ProfessorPageOutputBoundary presenter = new ProfessorPageOutputBoundary() {
            @Override
            public void prepareSuccessView(ProfessorPageOutputData outputData) {
                fail("Unexpected success view.");
            }

            @Override
            public void prepareFailView(String error) {
                fail("Unexpected failure: " + error);
            }
        };

        ProfessorPageInputBoundary interactor = new ProfessorPageInteractor(professorDAO, presenter, userDAO);
        SaveProfessorInputData inputData = new SaveProfessorInputData(username, professor);
        interactor.saveProfessor(inputData);

        // Check that the professor was added to the user's contacted professors
        assertEquals(1, user.getContactedProfessors().size());
        ContactedProfessor savedProfessor = user.getContactedProfessors().get(0);

        assertEquals(professor.getId(), savedProfessor.getId());
        assertEquals(professor.getName(), savedProfessor.getName());
        assertEquals(professor.getInstitution(), savedProfessor.getInstitution());
        assertFalse(savedProfessor.hasResponded());
        assertNotNull(savedProfessor.getContactedOn());

    }

    @Test
    void saveProfessorUserNotFound() {
        Professor professor = createProfessor();

        InMemoryProfessorPageDataAccess professorDAO = new InMemoryProfessorPageDataAccess();

        InMemoryUserProfileDataAccessObject userDAO = new InMemoryUserProfileDataAccessObject();

        ProfessorPageOutputBoundary presenter = new ProfessorPageOutputBoundary() {
            @Override
            public void prepareSuccessView(ProfessorPageOutputData outputData) {
                fail("Success view should not be called.");
            }

            @Override
            public void prepareFailView(String error) {
                assertEquals("User not found.", error);
            }
        };

        ProfessorPageInputBoundary interactor = new ProfessorPageInteractor(professorDAO, presenter, userDAO);
        SaveProfessorInputData inputData = new SaveProfessorInputData(username, professor);
        interactor.saveProfessor(inputData);
    }

    @Test
    void saveNullProfessor() {
        User user = createUser();
        InMemoryProfessorPageDataAccess professorDAO = new InMemoryProfessorPageDataAccess();
        InMemoryUserProfileDataAccessObject userDAO = new InMemoryUserProfileDataAccessObject();
        userDAO.add(user);

        ProfessorPageOutputBoundary presenter = new ProfessorPageOutputBoundary() {
            @Override
            public void prepareSuccessView(ProfessorPageOutputData outputData) {
                fail("Success view should not be called.");
            }

            @Override
            public void prepareFailView(String error) {
                assertEquals("Professor not found.", error);
            }
        };

        ProfessorPageInputBoundary interactor = new ProfessorPageInteractor(professorDAO, presenter, userDAO);
        SaveProfessorInputData inputData = new SaveProfessorInputData(username, null);
        interactor.saveProfessor(inputData);
        assertEquals(0, user.getContactedProfessors().size());
    }

}
