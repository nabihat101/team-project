package use_case.EmailGeneration;

import entities.User;
import entities.Professor;

import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

public class EmailGenerationInteractor implements EmailGenerationInputBoundary {
    private static final Logger LOGGER =
            Logger.getLogger(EmailGenerationInteractor.class.getName());

    private final EmailGenerationDataAccessInterface emailDataAccessObject;
    private final EmailGenerationOutputBoundary emailPresenter;

    /**
     * Constructor for class
     * @param emailDataAccessObject   the data access object for email generation
     * @param emailPresenter          the presenter for email generation
     */
    public EmailGenerationInteractor(EmailGenerationDataAccessInterface emailDataAccessObject,
                                     EmailGenerationOutputBoundary emailPresenter) {
        this.emailDataAccessObject = emailDataAccessObject;
        this.emailPresenter = emailPresenter;
    }

    /**
     * Execute the use case.
     * @param emailGenerationInputData the input data
     */
    @Override
    public void execute(EmailGenerationInputData emailGenerationInputData) {
        try {
            if (emailGenerationInputData == null) {
                emailPresenter.prepareFailureView("Email generation data is missing.");
                return;
            }

            final String professorID = emailGenerationInputData.getProfessorID();
            final String username = emailGenerationInputData.getUsername();
            final String brief = emailGenerationInputData.getEmailBrief();

            if (professorID == null || professorID.isBlank()) {
                emailPresenter.prepareFailureView("A professor must be selected.");
                return;
            }
            if (username == null || username.isBlank()) {
                emailPresenter.prepareFailureView("A user must be logged in.");
                return;
            }
            if (brief == null || brief.isBlank()) {
                emailPresenter.prepareFailureView("Please provide a purpose for the email.");
                return;
            }

            Professor professor =
                    emailDataAccessObject.getProfessorByID(professorID);
            User user =
                    emailDataAccessObject.getUserByUsername(username);

            if (professor == null) {
                emailPresenter.prepareFailureView("The selected professor could not be found.");
                return;
            }
            if (user == null) {
                emailPresenter.prepareFailureView("The user could not be found.");
                return;
            }

            final List<String> researchAreas = professor.getResearchAreas();
            final List<String> userInterests = user.getInterests();

            if (userInterests.isEmpty()) {
                emailPresenter.prepareFailureView("The user has not provided any relevant interests.");
                return;
            }

            final String research = String.join(", ", researchAreas);
            final String interest = String.join(", ", userInterests);
            final String context =
                    "Professor " + professor.getName()
                    + " from " + professor.getInstitution()
                    + " with research in " + research
                    + ", user is interested in " + interest;
            final String instruction =
                    "Generate a cold email using the given information "
                    + "for the purpose of " + brief;

            final List<String> generatedEmail =
                    emailDataAccessObject.generateEmail(context, instruction);

            if (generatedEmail == null || generatedEmail.size() < 2) {
                emailPresenter.prepareFailureView("Unable to generate email.");
                return;
            }

            final String subject = generatedEmail.get(0);
            final String body = generatedEmail.get(1);

            if (subject == null || subject.isBlank()
                    || body == null || body.isBlank()) {
                emailPresenter.prepareFailureView("Unable to generate email.");
                return;
            }

            EmailGenerationOutputData outputData =
                    new EmailGenerationOutputData(subject, body);
            emailPresenter.prepareSuccessView(outputData);
        }
        catch (RuntimeException exception) {
            LOGGER.log(Level.SEVERE, "Email generation failed", exception);
            emailPresenter.prepareFailureView("Unable to generate email.");
        }
    }
}
