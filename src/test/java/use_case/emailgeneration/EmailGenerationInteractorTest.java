package use_case.emailgeneration;

import entities.Professor;
import entities.User;
import org.junit.jupiter.api.Test;
import use_case.EmailGeneration.EmailGenerationDataAccessInterface;
import use_case.EmailGeneration.EmailGenerationInputData;
import use_case.EmailGeneration.EmailGenerationInteractor;
import use_case.EmailGeneration.EmailGenerationOutputBoundary;
import use_case.EmailGeneration.EmailGenerationOutputData;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

/** Tests for EmailGenerationInteractor using in-memory data and a recording presenter. */
class EmailGenerationInteractorTest {

    private static class InMemoryEmailData implements EmailGenerationDataAccessInterface {
        private Professor professor;
        private User user;
        private List<String> generatedEmail;
        private String context;
        private String instruction;
        private boolean shouldThrow;

        void addProfessor(Professor professor) {
            this.professor = professor;
        }

        void addUser(User user) {
            this.user = user;
        }

        @Override
        public Professor getProfessorByID(String professorID) {
            return professor;
        }

        @Override
        public User getUserByUsername(String username) {
            return user;
        }

        @Override
        public List<String> generateEmail(String context, String instruction) {
            if (shouldThrow) {
                throw new RuntimeException("Email service unavailable");
            }
            this.context = context;
            this.instruction = instruction;
            return generatedEmail;
        }
    }

    private static class TestPresenter implements EmailGenerationOutputBoundary {
        private EmailGenerationOutputData successData;
        private String errorMessage;

        @Override
        public void prepareSuccessView(EmailGenerationOutputData outputData) {
            this.successData = outputData;
        }

        @Override
        public void prepareFailureView(String message) {
            this.errorMessage = message;
        }
    }

    private Professor createProfessor() {
        return new Professor(
                "P1",
                "Dr. Smith",
                "University of Toronto",
                List.of("Robotics", "Artificial Intelligence"),
                new ArrayList<>());
    }

    private User createUser(List<String> interests) {
        return new User(
                "dana",
                "password",
                interests,
                List.of("University of Toronto"));
    }

    @Test
    void successGeneratesEmailTest() {
        InMemoryEmailData emailData = new InMemoryEmailData();
        emailData.addProfessor(createProfessor());
        emailData.addUser(createUser(List.of("Machine Learning", "Databases")));
        emailData.generatedEmail = List.of(
                "Research opportunity inquiry",
                "Dear Dr. Smith, I am interested in your research.");

        TestPresenter presenter = new TestPresenter();
        EmailGenerationInteractor interactor =
                new EmailGenerationInteractor(emailData, presenter);

        interactor.execute(
                new EmailGenerationInputData("P1", "dana", "Ask about undergraduate research"));

        assertNull(presenter.errorMessage);
        assertEquals("Research opportunity inquiry", presenter.successData.getSubject());
        assertEquals(
                "Dear Dr. Smith, I am interested in your research.",
                presenter.successData.getBody());
        assertEquals(
                "Professor Dr. Smith from University of Toronto with research in "
                        + "Robotics, Artificial Intelligence, user is interested in "
                        + "Machine Learning, Databases",
                emailData.context);
        assertEquals(
                "Generate a cold email using the given information "
                        + "for the purpose of Ask about undergraduate research",
                emailData.instruction);
    }

    @Test
    void failureMissingInputTest() {
        TestPresenter presenter = new TestPresenter();
        EmailGenerationInteractor interactor =
                new EmailGenerationInteractor(new InMemoryEmailData(), presenter);

        interactor.execute(null);

        assertEquals("Email generation data is missing.", presenter.errorMessage);
        assertNull(presenter.successData);
    }

    @Test
    void failureMissingProfessorIdTest() {
        TestPresenter presenter = new TestPresenter();
        EmailGenerationInteractor interactor =
                new EmailGenerationInteractor(new InMemoryEmailData(), presenter);

        interactor.execute(new EmailGenerationInputData(" ", "dana", "Ask about research"));

        assertEquals("A professor must be selected.", presenter.errorMessage);
    }

    @Test
    void failureMissingUsernameTest() {
        TestPresenter presenter = new TestPresenter();
        EmailGenerationInteractor interactor =
                new EmailGenerationInteractor(new InMemoryEmailData(), presenter);

        interactor.execute(new EmailGenerationInputData("P1", "", "Ask about research"));

        assertEquals("A user must be logged in.", presenter.errorMessage);
    }

    @Test
    void failureMissingBriefTest() {
        TestPresenter presenter = new TestPresenter();
        EmailGenerationInteractor interactor =
                new EmailGenerationInteractor(new InMemoryEmailData(), presenter);

        interactor.execute(new EmailGenerationInputData("P1", "dana", " "));

        assertEquals("Please provide a purpose for the email.", presenter.errorMessage);
    }

    @Test
    void failureProfessorNotFoundTest() {
        InMemoryEmailData emailData = new InMemoryEmailData();
        emailData.addUser(createUser(List.of("Robotics")));
        TestPresenter presenter = new TestPresenter();

        EmailGenerationInteractor interactor =
                new EmailGenerationInteractor(emailData, presenter);
        interactor.execute(new EmailGenerationInputData("P404", "dana", "Ask about research"));

        assertEquals("The selected professor could not be found.", presenter.errorMessage);
    }

    @Test
    void failureUserNotFoundTest() {
        InMemoryEmailData emailData = new InMemoryEmailData();
        emailData.addProfessor(createProfessor());
        TestPresenter presenter = new TestPresenter();

        EmailGenerationInteractor interactor =
                new EmailGenerationInteractor(emailData, presenter);
        interactor.execute(new EmailGenerationInputData("P1", "unknown", "Ask about research"));

        assertEquals("The user could not be found.", presenter.errorMessage);
    }

    @Test
    void failureUserHasNoInterestsTest() {
        InMemoryEmailData emailData = new InMemoryEmailData();
        emailData.addProfessor(createProfessor());
        emailData.addUser(createUser(List.of()));
        TestPresenter presenter = new TestPresenter();

        EmailGenerationInteractor interactor =
                new EmailGenerationInteractor(emailData, presenter);
        interactor.execute(new EmailGenerationInputData("P1", "dana", "Ask about research"));

        assertEquals(
                "The user has not provided any relevant interests.",
                presenter.errorMessage);
    }

    @Test
    void failureGeneratedEmailIsMissingTest() {
        InMemoryEmailData emailData = new InMemoryEmailData();
        emailData.addProfessor(createProfessor());
        emailData.addUser(createUser(List.of("Robotics")));
        emailData.generatedEmail = List.of("Subject only");
        TestPresenter presenter = new TestPresenter();

        EmailGenerationInteractor interactor =
                new EmailGenerationInteractor(emailData, presenter);
        interactor.execute(new EmailGenerationInputData("P1", "dana", "Ask about research"));

        assertEquals("Unable to generate email.", presenter.errorMessage);
    }

    @Test
    void failureGeneratedSubjectOrBodyIsBlankTest() {
        InMemoryEmailData emailData = new InMemoryEmailData();
        emailData.addProfessor(createProfessor());
        emailData.addUser(createUser(List.of("Robotics")));
        emailData.generatedEmail = List.of(" ", "Dear Dr. Smith");
        TestPresenter presenter = new TestPresenter();

        EmailGenerationInteractor interactor =
                new EmailGenerationInteractor(emailData, presenter);
        interactor.execute(new EmailGenerationInputData("P1", "dana", "Ask about research"));

        assertEquals("Unable to generate email.", presenter.errorMessage);
    }

    @Test
    void failureDataAccessThrowsTest() {
        InMemoryEmailData emailData = new InMemoryEmailData();
        emailData.addProfessor(createProfessor());
        emailData.addUser(createUser(List.of("Robotics")));
        emailData.shouldThrow = true;
        TestPresenter presenter = new TestPresenter();

        EmailGenerationInteractor interactor =
                new EmailGenerationInteractor(emailData, presenter);
        interactor.execute(new EmailGenerationInputData("P1", "dana", "Ask about research"));

        assertEquals("Unable to generate email.", presenter.errorMessage);
    }
}
