package use_case.UserProfile;

import entities.ResearchPaper;
import entities.User;
import entities.ContactedProfessor;

import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;

public class UserProfileInteractor implements UserProfileInputBoundary {

    private final UserProfileDataAccessInterface userProfileDataAccess;
    private final UserProfileOutputBoundary userProfilePresenter;

    public UserProfileInteractor(UserProfileDataAccessInterface userProfileDataAccess,
                                 UserProfileOutputBoundary userProfilePresenter) {

        this.userProfileDataAccess = userProfileDataAccess;
        this.userProfilePresenter = userProfilePresenter;

    }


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


    @Override
    // probably shouldn't ever be reached, but just in case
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
    @Override
    public void updateUserPreferences(String username, List<String> interests, List<String> institutions) {

        // again, shouldn't be reached, but just in case
        if (!userProfileDataAccess.updateUserPreferences(username, interests, institutions)) {
            userProfilePresenter.prepareFailureView("Unable to update your profile.");
            return;
        }
        execute(new UserProfileInputData(username));
    }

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

    @Override
    public void removeSavedPaper(String username, String paperId) {
        if (!userProfileDataAccess.removeSavedPaper(username, paperId)) {
            userProfilePresenter.prepareFailureView("Unable to remove this paper.");
            return;
        }
        execute(new UserProfileInputData(username));

    }
}
