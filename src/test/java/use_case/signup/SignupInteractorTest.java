package use_case.signup;

import entities.User;
import entities.UserFactory;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/** tests for SignupInteractor. uses a fake dao so we don't write to users.json. */
class SignupInteractorTest {

    /** fake user dao, just a hashmap. */
    private static class InMemorySignupData implements SignupDAInterface {
        private final Map<String, User> users = new HashMap<>();

        @Override
        public boolean existsByName(String username) {
            return users.containsKey(username);
        }

        @Override
        public void save(User user) {
            users.put(user.getUsername(), user);
        }
    }

    @Test
    void successTest() {
        SignupInputData inputData = new SignupInputData("dana", "pass", "pass",
                List.of("Robotics"), List.of("University of Toronto"));
        InMemorySignupData userRepository = new InMemorySignupData();

        // this presenter checks that dana got saved and the output is right
        SignupOutputBoundary successPresenter = new SignupOutputBoundary() {
            @Override
            public void prepareSuccessView(SignupOutputData user) {
                assertEquals("dana", user.getUsername());
                assertTrue(userRepository.existsByName("dana"));
            }

            @Override
            public void prepareFailView(String error) {
                fail("Use case failure is unexpected.");
            }

            @Override
            public void switchToLoginView() {
                // not needed here
            }
        };

        SignupInputBoundary interactor = new SignupInteractor(userRepository, successPresenter, new UserFactory());
        interactor.execute(inputData);
    }

    @Test
    void failureUserExistsTest() {
        SignupInputData inputData = new SignupInputData("dana", "other", "other",
                List.of("Robotics"), List.of());
        InMemorySignupData userRepository = new InMemorySignupData();

        // add dana first so the username is taken
        userRepository.save(new UserFactory().create("dana", "pass", List.of("Robotics"), List.of()));

        SignupOutputBoundary failurePresenter = new SignupOutputBoundary() {
            @Override
            public void prepareSuccessView(SignupOutputData user) {
                fail("Use case success is unexpected.");
            }

            @Override
            public void prepareFailView(String error) {
                assertEquals("User already exists.", error);
            }

            @Override
            public void switchToLoginView() {
                // not needed here
            }
        };

        SignupInputBoundary interactor = new SignupInteractor(userRepository, failurePresenter, new UserFactory());
        interactor.execute(inputData);
    }

    @Test
    void failurePasswordMismatchTest() {
        SignupInputData inputData = new SignupInputData("dana", "pass", "pas",
                List.of("Robotics"), List.of());
        InMemorySignupData userRepository = new InMemorySignupData();

        SignupOutputBoundary failurePresenter = new SignupOutputBoundary() {
            @Override
            public void prepareSuccessView(SignupOutputData user) {
                fail("Use case success is unexpected.");
            }

            @Override
            public void prepareFailView(String error) {
                assertEquals("Passwords don't match.", error);
            }

            @Override
            public void switchToLoginView() {
                // not needed here
            }
        };

        SignupInputBoundary interactor = new SignupInteractor(userRepository, failurePresenter, new UserFactory());
        interactor.execute(inputData);
    }

    @Test
    void failureEmptyPasswordTest() {
        SignupInputData inputData = new SignupInputData("dana", "", "",
                List.of("Robotics"), List.of());
        InMemorySignupData userRepository = new InMemorySignupData();

        SignupOutputBoundary failurePresenter = new SignupOutputBoundary() {
            @Override
            public void prepareSuccessView(SignupOutputData user) {
                fail("Use case success is unexpected.");
            }

            @Override
            public void prepareFailView(String error) {
                assertEquals("New password cannot be empty", error);
            }

            @Override
            public void switchToLoginView() {
                // not needed here
            }
        };

        SignupInputBoundary interactor = new SignupInteractor(userRepository, failurePresenter, new UserFactory());
        interactor.execute(inputData);
    }

    @Test
    void failureNoTopicsTest() {
        SignupInputData inputData = new SignupInputData("dana", "pass", "pass",
                List.of(), List.of());
        InMemorySignupData userRepository = new InMemorySignupData();

        SignupOutputBoundary failurePresenter = new SignupOutputBoundary() {
            @Override
            public void prepareSuccessView(SignupOutputData user) {
                fail("Use case success is unexpected.");
            }

            @Override
            public void prepareFailView(String error) {
                assertEquals("Please select at least one research area.", error);
            }

            @Override
            public void switchToLoginView() {
                // not needed here
            }
        };

        SignupInputBoundary interactor = new SignupInteractor(userRepository, failurePresenter, new UserFactory());
        interactor.execute(inputData);
    }

    @Test
    void failureEmptyUsernameTest() {
        SignupInputData inputData = new SignupInputData("", "pass", "pass",
                List.of("Robotics"), List.of());
        InMemorySignupData userRepository = new InMemorySignupData();

        SignupOutputBoundary failurePresenter = new SignupOutputBoundary() {
            @Override
            public void prepareSuccessView(SignupOutputData user) {
                fail("Use case success is unexpected.");
            }

            @Override
            public void prepareFailView(String error) {
                assertEquals("Username cannot be empty", error);
            }

            @Override
            public void switchToLoginView() {
                // not needed here
            }
        };

        SignupInputBoundary interactor = new SignupInteractor(userRepository, failurePresenter, new UserFactory());
        interactor.execute(inputData);
    }

    @Test
    void switchToLoginViewTest() {
        InMemorySignupData userRepository = new InMemorySignupData();
        final boolean[] switched = {false};

        SignupOutputBoundary presenter = new SignupOutputBoundary() {
            @Override
            public void prepareSuccessView(SignupOutputData user) {
                fail("Use case success is unexpected.");
            }

            @Override
            public void prepareFailView(String error) {
                fail("Use case failure is unexpected.");
            }

            @Override
            public void switchToLoginView() {
                switched[0] = true;
            }
        };

        SignupInputBoundary interactor = new SignupInteractor(userRepository, presenter, new UserFactory());
        interactor.switchToLoginView();
        assertTrue(switched[0]);
    }
}