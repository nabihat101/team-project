package use_case.userprofile;

import data_access.UserProfileDataAccessObject;
import entities.ResearchPaper;
import entities.User;
import entities.ContactedProfessor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class UserProfileDataAccessObjectTest {

    private static final String USERNAME = "iman";
    private static final String PROFESSOR_NAME = "Professor One";
    private static final String PROFESSOR_INSTITUTION = "University of Toronto";

    private UserProfileDataAccessObject dataAccess;
    private InMemoryUserProfileDataAccess inMemoryDataAccess;

    @BeforeEach
    void setUp() {
        dataAccess = new UserProfileDataAccessObject();
        inMemoryDataAccess = new InMemoryUserProfileDataAccess(USERNAME);
        inMemoryDataAccess.addSavedPaper(new ResearchPaper(
                "W2896457183",
                "BERT: Pre-training of Deep Bidirectional Transformers for Language Understanding",
                List.of("Jacob Devlin", "Ming-Wei Chang", "Kenton Lee",
                        "Kristina Toutanova"),
                2018,
                "Introduces BERT, a bidirectional language model pretrained on unlabeled "
                        + "text and adapted to downstream language tasks.",
                "https://arxiv.org/abs/1810.04805"));
        inMemoryDataAccess.addContactedProfessor(new ContactedProfessor(
                "uoft-prof-1",
                PROFESSOR_NAME,
                PROFESSOR_INSTITUTION,
                List.of("AI", "Machine Learning"),
                List.of(),
                LocalDate.of(2026, 11, 20),
                false));
    }

    @Test
    void getUserReturnsUserFromFile() {
        User user = dataAccess.getUser(USERNAME);

        assertEquals(USERNAME, user.getUsername());
        assertEquals("password", user.getPassword());
        assertEquals(List.of("Computer Networks and Communications"), user.getInterests());
        assertEquals(List.of("University of Toronto"), user.getInstitutions());
        assertEquals("W2896457183", user.getSavedPapers().get(0).getId());
        assertEquals(PROFESSOR_NAME, user.getContactedProfessors().get(0).getName());
    }

    @Test
    void updateSavedPapersCanBeReadBack() {
        ResearchPaper replacement = new ResearchPaper("paper-2", "Another Paper",
                List.of("B. Author"), 2023, "Another abstract", "https://example.com/another");
        inMemoryDataAccess.updateSavedPapers(USERNAME, List.of(replacement));

        assertEquals("paper-2",
                inMemoryDataAccess.getSavedPapers(USERNAME).get(0).getId());
    }

    @Test
    void updateUserPreferencesCanBeReadBack() {
        inMemoryDataAccess.updateUserPreferences(USERNAME, List.of("Robotics"),
                List.of("University of Waterloo"));

        User updatedUser = inMemoryDataAccess.getUser(USERNAME);
        assertEquals(List.of("Robotics"), updatedUser.getInterests());
        assertEquals(List.of("University of Waterloo"), updatedUser.getInstitutions());
    }

    @Test
    void updateContactResponseStatusCanBeReadBack() {
        inMemoryDataAccess.updateContactResponseStatus(USERNAME, PROFESSOR_NAME,
                PROFESSOR_INSTITUTION, true);

        assertTrue(inMemoryDataAccess
                .getContactedProfessors(USERNAME).get(0).hasResponded());
    }
}
