package use_case.UserProfile;

import entities.ResearchPaper;
import entities.User;
import entities.ContactedProfessor;

import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;

/** Implements the user profile use case by coordinating persistence and presentation. */
public class UserProfileInteractor implements UserProfileInputBoundary {

    private final UserProfileDataAccessInterface userProfileDataAccess;
    private final UserProfileOutputBoundary userProfilePresenter;

    /**
     * Creates the interactor with its persistence and output boundaries.
     *
     * @param userProfileDataAccess gateway for loading and changing profile data
     * @param userProfilePresenter boundary for presenting success and failure results
     */
    public UserProfileInteractor(UserProfileDataAccessInterface userProfileDataAccess,
                                 UserProfileOutputBoundary userProfilePresenter) {

        this.userProfileDataAccess = userProfileDataAccess;
        this.userProfilePresenter = userProfilePresenter;

    }

    /**
     * Loads a user's profile and presents its display data.
     *
     * @param inputData data identifying the user to load
     */
    @Override
    public void execute(UserProfileInputData inputData) {
        final User user = userProfileDataAccess.getUser(inputData.getUsername());

        final List<SavedPaperOutputData> savedPapers = new ArrayList<>();
        for (ResearchPaper paper : userProfileDataAccess.getSavedPapers(inputData.getUsername())) {
            savedPapers.add(new SavedPaperOutputData(
                    paper.getId(), paper.getTitle(), paper.getAuthors(), paper.getYear(),
                    paper.getAbstractText(), paper.getUrl()));
        }

        final List<ContactedProfessorOutputData> contactedProfessors =
                new ArrayList<>();
        for (ContactedProfessor professor
                : userProfileDataAccess.getContactedProfessors(inputData.getUsername())) {
            contactedProfessors.add(new ContactedProfessorOutputData(
                    professor.getName(), professor.getInstitution(), professor.getContactedOn(),
                    professor.hasResponded()));
        }

        userProfilePresenter.prepareSuccessView(new UserProfileOutputData(
                user.getUsername(), user.getInterests(), user.getInstitutions(), savedPapers,
                contactedProfessors));
    }

    /**
     * Updates a contacted professor's response status and reloads the profile.
     *
     * @param username user's username
     * @param professorName professor's name
     * @param institution professor's institution
     * @param responded whether the professor has responded
     */
    @Override
    public void updateContactResponseStatus(String username, String professorName,
                                            String institution, boolean responded) {
        try {
            userProfileDataAccess.updateContactResponseStatus(
                    username, professorName, institution, responded);
            execute(new UserProfileInputData(username));
        } catch (NoSuchElementException exception) {
            userProfilePresenter.prepareFailureView(
                    "Unable to update this professor's response status.");
        }
    }

    /**
     * Updates profile preferences and reloads the profile, or presents a failure.
     *
     * @param username user's username
     * @param interests updated research interests
     * @param institutions updated preferred institutions
     */
    @Override
    public void updateUserPreferences(String username, List<String> interests, List<String> institutions) {

        if (!userProfileDataAccess.updateUserPreferences(username, interests, institutions)) {
            userProfilePresenter.prepareFailureView("Unable to update your profile.");
            return;
        }
        execute(new UserProfileInputData(username));
    }

    /**
     * Saves a paper to the user's profile.
     *
     * @param inputData data describing the user and paper to save
     * @return {@code true} if saved, or {@code false} if the paper was already present
     * @throws NoSuchElementException if the user does not exist
     */
    @Override
    public boolean savePaper(SavePaperInputData inputData) {
        final User user = userProfileDataAccess.getUser(inputData.getUsername());
        if (user == null) {
            throw new NoSuchElementException("User not found: " + inputData.getUsername());
        }

        final ResearchPaper paper = new ResearchPaper(
                inputData.getPaperId(), inputData.getTitle(), inputData.getAuthors(),
                inputData.getYear(), inputData.getAbstractText(), inputData.getUrl());

        if (!user.addSavedPaper(paper)) {
            return false;
        }

        userProfileDataAccess.updateSavedPapers(inputData.getUsername(), user.getSavedPapers());
        return true;

    }
    /**
     * Removes a paper from the user's profile and reloads the profile.
     *
     * @param username user's username
     * @param paperId identifier of the paper to remove
     */
    @Override
    public void removeSavedPaper(String username, String paperId) {
        if (!userProfileDataAccess.removeSavedPaper(username, paperId)) {
            userProfilePresenter.prepareFailureView("Unable to remove this paper.");
            return;
        }
        execute(new UserProfileInputData(username));

    }
}
