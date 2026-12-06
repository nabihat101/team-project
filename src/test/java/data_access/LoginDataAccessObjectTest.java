package data_access;

import entities.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import use_case.LoginUseCase.LoginDataAccessInterface;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LoginDataAccessObjectTest {

    @TempDir
    Path temporaryDirectory;

    private Path usersFile;
    private LoginDataAccessInterface dataAccess;

    @BeforeEach
    void setUp() throws Exception {
        usersFile = temporaryDirectory.resolve("users.json");
        Files.writeString(usersFile, "{\"users\":[{"
                + "\"username\":\"sam\",\"password\":\"password\","
                + "\"interests\":[\"Machine Learning\"],"
                + "\"institutions\":[\"University of Toronto\"],"
                + "\"savedPapers\":[],\"contactedProfessors\":[]}]} ");
        dataAccess = new UserProfileDataAccessObject(usersFile);
    }

    @Test
    void looksUpUsersAndTracksTheLoggedInUsername() {
        assertTrue(dataAccess.existsByUsername("sam"));
        assertFalse(dataAccess.existsByUsername("unknown"));

        User user = dataAccess.get("sam");
        assertNotNull(user);
        assertEquals("sam", user.getUsername());
        assertEquals("password", user.getPassword());
        assertEquals(List.of("Machine Learning"), user.getInterests());

        dataAccess.setUsername("sam");
        assertEquals("sam", dataAccess.getUsername());
    }

    @Test
    void savesUserCredentialsAndProfileForSubsequentLogins() {
        dataAccess.save(new User("new-user", "secret", List.of("Robotics"),
                List.of("University of Waterloo")));

        User loadedUser = new UserProfileDataAccessObject(usersFile).get("new-user");
        assertNotNull(loadedUser);
        assertEquals("secret", loadedUser.getPassword());
        assertEquals(List.of("Robotics"), loadedUser.getInterests());
        assertEquals(List.of("University of Waterloo"), loadedUser.getInstitutions());
        assertTrue(loadedUser.getSavedPapers().isEmpty());
        assertTrue(loadedUser.getContactedProfessors().isEmpty());
    }
}
