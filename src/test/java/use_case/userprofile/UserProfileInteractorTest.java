package use_case.userprofile;

import entities.ContactedProfessor;
import entities.ResearchPaper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import use_case.UserProfile.ContactedProfessorOutputData;
import use_case.UserProfile.SavePaperInputData;
import use_case.UserProfile.SavedPaperOutputData;
import use_case.UserProfile.UserProfileInteractor;
import use_case.UserProfile.UserProfileInputData;
import use_case.UserProfile.UserProfileOutputBoundary;
import use_case.UserProfile.UserProfileOutputData;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.*;

class UserProfileInteractorTest {

    private static final String USERNAME = "iman";
    private static final String SAVED_PAPER_ID = "W2896457183";
    private static final String PROFESSOR_NAME = "Professor One";
    private static final String PROFESSOR_INSTITUTION = "University of Toronto";
    private InMemoryUserProfileDataAccess dataAccess;
    private TestPresenter presenter;
    private UserProfileInteractor interactor;

    private static class TestPresenter implements UserProfileOutputBoundary {
        private UserProfileOutputData successData;
        private String error;

        @Override
        public void prepareSuccessView(UserProfileOutputData outputData) {
            successData = outputData;
        }

        @Override
        public void prepareFailureView(String error) {
            this.error = error;
        }
    }

    @BeforeEach
    void setUp() {
        dataAccess = new InMemoryUserProfileDataAccess(USERNAME);
        dataAccess.updateUserPreferences(USERNAME,
                List.of("Computer Networks and Communications"),
                List.of("University of Toronto"));
        dataAccess.addSavedPaper(new ResearchPaper(
                SAVED_PAPER_ID,
                "BERT: Pre-training of Deep Bidirectional Transformers for Language Understanding",
                List.of("Jacob Devlin", "Ming-Wei Chang", "Kenton Lee",
                        "Kristina Toutanova"),
                2018,
                "Introduces BERT, a bidirectional language model pretrained on unlabeled "
                        + "text and adapted to downstream language tasks.",
                "https://arxiv.org/abs/1810.04805"));
        dataAccess.addContactedProfessor(new ContactedProfessor(
                "uoft-prof-1", PROFESSOR_NAME, PROFESSOR_INSTITUTION,
                LocalDate.of(2026, 11, 20), false));
        presenter = new TestPresenter();
        interactor = new UserProfileInteractor(dataAccess, presenter);
    }

    @Test
    void executePresentsUserProfileAndMapsSavedPapersAndContactedProfessors() {
        interactor.execute(new UserProfileInputData(USERNAME));

        assertNull(presenter.error);
        assertEquals(USERNAME, presenter.successData.getUsername());
        assertEquals(List.of("Computer Networks and Communications"),
                presenter.successData.getInterests());
        assertEquals(List.of("University of Toronto"), presenter.successData.getInstitutions());

        SavedPaperOutputData savedPaper = presenter.successData.getSavedPapers().get(0);
        assertEquals(SAVED_PAPER_ID, savedPaper.getId());
        assertEquals("BERT: Pre-training of Deep Bidirectional Transformers for Language Understanding",
                savedPaper.getTitle());
        assertEquals(List.of("Jacob Devlin", "Ming-Wei Chang", "Kenton Lee",
                "Kristina Toutanova"), savedPaper.getAuthors());
        assertEquals(2018, savedPaper.getYear());
        assertEquals("Introduces BERT, a bidirectional language model pretrained on unlabeled "
                + "text and adapted to downstream language tasks.", savedPaper.getAbstractText());
        assertEquals("https://arxiv.org/abs/1810.04805", savedPaper.getUrl());

        ContactedProfessorOutputData contactedProfessor =
                presenter.successData.getContactedProfessors().get(0);
        assertEquals(PROFESSOR_NAME, contactedProfessor.getName());
        assertEquals(PROFESSOR_INSTITUTION, contactedProfessor.getInstitution());
        assertEquals(LocalDate.of(2026, 11, 20), contactedProfessor.getContactedOn());
        assertFalse(contactedProfessor.hasResponded());
    }

    @Test
    void executeThrowsWhenUserDoesNotExist() {
        boolean threwException = false;
        try {
            interactor.execute(new UserProfileInputData("unknown"));
        } catch (NullPointerException exception) {
            threwException = true;
        }
        assertTrue(threwException);
    }

    @Test
    void updateContactResponseStatusUpdatesProfessorAndPresentsRefreshedProfile() {
        interactor.updateContactResponseStatus(
                USERNAME, PROFESSOR_NAME, PROFESSOR_INSTITUTION, true);

        assertNull(presenter.error);
        assertNotNull(presenter.successData);
        assertTrue(presenter.successData.getContactedProfessors().get(0).hasResponded());
    }

    @Test
    void updateContactResponseStatusPresentsFailureWhenProfessorIsNotFound() {
        interactor.updateContactResponseStatus(USERNAME, "Unknown", "Unknown University", true);

        assertNull(presenter.successData);
        assertEquals("Unable to update this professor's response status.", presenter.error);
    }

    @Test
    void updateUserPreferencesUpdatesAndPresentsProfile() {
        List<String> interests = new ArrayList<>();
        interests.add("Robotics");
        List<String> institutions = new ArrayList<>();
        institutions.add("University of Waterloo");
        interactor.updateUserPreferences(
                USERNAME, interests, institutions);

        assertNull(presenter.error);
        assertEquals(interests, presenter.successData.getInterests());
        assertEquals(institutions, presenter.successData.getInstitutions());
    }

    @Test
    void updateUserPreferencesPresentsFailureWhenUserIsNotFound() {
        interactor.updateUserPreferences("unknown", List.of(), List.of());

        assertNull(presenter.successData);
        assertEquals("Unable to update your profile.", presenter.error);
    }

    @Test
    void savePaperPersistsPaperForUser() {
        boolean saved = interactor.savePaper(new SavePaperInputData(
                USERNAME, "paper-2", "Another Paper", List.of("B. Author"), 2023,
                "Another abstract", "https://example.com/another"));

        assertTrue(saved);
        assertEquals(2, dataAccess.getSavedPapers(USERNAME).size());
        assertEquals("paper-2", dataAccess.getSavedPapers(USERNAME).get(1).getId());
        assertEquals("Another Paper", dataAccess.getSavedPapers(USERNAME).get(1).getTitle());
    }

    @Test
    void savePaperReturnsFalseWhenPaperIsAlreadySaved() {
        boolean saved = interactor.savePaper(new SavePaperInputData(
                USERNAME, SAVED_PAPER_ID,
                "BERT: Pre-training of Deep Bidirectional Transformers for Language Understanding",
                List.of("Jacob Devlin", "Ming-Wei Chang", "Kenton Lee",
                        "Kristina Toutanova"),
                2018,
                "Introduces BERT, a bidirectional language model pretrained on unlabeled "
                        + "text and adapted to downstream language tasks.",
                "https://arxiv.org/abs/1810.04805"));

        assertFalse(saved);
        assertEquals(1, dataAccess.getSavedPapers(USERNAME).size());
    }

    @Test
    void savePaperThrowsWhenUserDoesNotExist() {
        SavePaperInputData inputData = new SavePaperInputData(
                "unknown", "paper-2", "Another Paper", List.of("B. Author"), 2023,
                "Another abstract", "https://example.com/another");

        assertThrows(NoSuchElementException.class, () -> interactor.savePaper(inputData));
    }

    @Test
    void removeSavedPaperRemovesPaperAndPresentsRefreshedProfile() {
        interactor.removeSavedPaper(USERNAME, SAVED_PAPER_ID);

        assertTrue(dataAccess.getSavedPapers(USERNAME).isEmpty());
        assertNotNull(presenter.successData);
        assertTrue(presenter.successData.getSavedPapers().isEmpty());
        assertNull(presenter.error);
    }

    @Test
    void removeSavedPaperPresentsFailureWhenPaperIsNotFound() {
        interactor.removeSavedPaper(USERNAME, "missing-paper");

        assertNull(presenter.successData);
        assertEquals("Unable to remove this paper.", presenter.error);
    }
}

