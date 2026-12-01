package use_case.professorpages;

import entities.ContactedProfessor;
import entities.ResearchPaper;
import entities.User;
import use_case.UserProfile.UserProfileDataAccessInterface;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class InMemoryUserProfileDataAccessObject implements UserProfileDataAccessInterface {

    private final Map<String, User> users = new HashMap<>();

    /**
     * Adds a user so that we can test
     * @param user
     */
    public void add(User user) {
        users.put(user.getUsername(), user);
    }


    /**
     * Returns the user
     * @param username      User's username
     * @return User
     */
    @Override
    public User getUser(String username) {
        return users.get(username);
    }

    /**
     *
     * @param username      User's username
     * @return
     */
    @Override
    public List<ResearchPaper> getSavedPapers(String username) {
        User user = users.get(username);

        if (user == null) {
            return new ArrayList<>();
        }

        return user.getSavedPapers();
    }

    /**
     * Returns contacted list of professors by user
     * @param username      User's username
     * @return list of professors
     */
    @Override
    public List<ContactedProfessor> getContactedProfessors(String username) {
        User user = users.get(username);

        if (user == null) {
            return new ArrayList<>();
        }

        return user.getContactedProfessors();
    }

    /**
     * Remove saved paper
     * @param username       User's username
     * @param paperId       The ID of the paper to be removed from the saved list
     * @return False
     */
    @Override
    public boolean removeSavedPaper(String username, String paperId) {
        return false;
    }

    /**
     * Update user preferences with parameters
     * @param username          User's username
     * @param interests         User's updated interests
     * @param institutions      User's updated preferred institutions
     * @return False
     */
    @Override
    public boolean updateUserPreferences(String username, List<String> interests, List<String> institutions) {
        return false;
    }

    /**
     * Saves contacted professor to user profile
     * @param username
     * @param professor
     */
    @Override
    public void saveContactedProfessor(String username, ContactedProfessor professor) {

    }

    /**
     * Update the contact status of the professor
     * @param username          User's username
     * @param professorName     Professor's name
     * @param institution       Insitutuion of the professor
     * @param responded         Whether they have responded or not
     * @return null
     */

    public ContactedProfessor updateContactResponseStatus(String username, String professorName, String institution, boolean responded) {
        return null;
    }

    /**
     * Update saved papers fake
     * @param username
     * @param researchPapers
     */
    public void updateSavedPapers(String username, List<ResearchPaper> researchPapers) {
    }
}
