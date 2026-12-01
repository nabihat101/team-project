package data_access;

import entities.ContactedProfessor;
import entities.ResearchPaper;
import entities.User;
import org.json.JSONArray;
import org.json.JSONObject;
import use_case.UserProfile.UserProfileDataAccessInterface;
import use_case.LoginUseCase.LoginDataAccessInterface;
import use_case.RankedProfessorCase.UserDataAccessInterface;
import use_case.signup.SignupDAInterface;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;

public class UserProfileDataAccessObject implements UserProfileDataAccessInterface, SignupDAInterface,
        LoginDataAccessInterface, UserDataAccessInterface {

    private final Path filePath;
    private final JSONObject document;
    private String username;

    public UserProfileDataAccessObject() {
        this(Path.of("users.json"));
    }

    public UserProfileDataAccessObject(Path filePath) {
        this.filePath = filePath;
        this.document = readDocument();
        if (!document.has("users")) {
            throw new IllegalStateException("JSON profile file must contain a users array.");
        }
        document.getJSONArray("users");
    }

    private JSONObject readDocument() {
        try {
            return new JSONObject(Files.readString(filePath, StandardCharsets.UTF_8));
        } catch (IOException exception) {
            throw new UncheckedIOException("Unable to read user profiles from " + filePath,
                    exception);
        }
    }

    private void writeDocument() {
        try {
            Path parent = filePath.getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            Files.writeString(filePath, document.toString(2), StandardCharsets.UTF_8);
        } catch (IOException exception) {
            throw new UncheckedIOException("Unable to save user profiles to " + filePath,
                    exception);
        }
    }

    private JSONObject findUser(String username) {
        JSONArray users = document.getJSONArray("users");
        for (int i = 0; i < users.length(); i++) {
            JSONObject user = users.getJSONObject(i);
            if (user.getString("username").equals(username)) {
                return user;
            }
        }
        return null;
    }

    private JSONObject requireUser(String username) {
        JSONObject user = findUser(username);
        if (user == null) {
            throw new NoSuchElementException("User not found: " + username);
        }
        return user;
    }

    @Override
    public User getUser(String username) {
        JSONObject profile = findUser(username);
        if (profile == null) {
            return null;
        }
        User user = new User(
                profile.getString("username"),
                profile.getString("password"),
                readStrings(profile.getJSONArray("interests")),
                readStrings(profile.getJSONArray("institutions"))
        );
        user.setContactedProfessors(readContactedProfessors(
                profile.getJSONArray("contactedProfessors")));
        user.setSavedPapers(readPapers(profile.getJSONArray("savedPapers")));
        return user;
    }

    @Override
    public List<ResearchPaper> getSavedPapers(String username) {
        return readPapers(requireUser(username).getJSONArray("savedPapers"));
    }

    @Override
    public List<ContactedProfessor> getContactedProfessors(String username) {
        return readContactedProfessors(
                requireUser(username).getJSONArray("contactedProfessors"));
    }

    @Override
    public boolean existsByUsername(String username) {
        return findUser(username) != null;
    }

    @Override
    public void save(User user) {
        JSONObject profile = findUser(user.getUsername());
        if (profile == null) {
            profile = new JSONObject();
            profile.put("username", user.getUsername());
            profile.put("savedPapers", new JSONArray());
            profile.put("contactedProfessors", new JSONArray());
            document.getJSONArray("users").put(profile);
        }
        profile.put("password", user.getPassword());
        profile.put("interests", new JSONArray(user.getInterests()));
        profile.put("institutions", new JSONArray(user.getInstitutions()));
        writeDocument();
    }

    @Override
    public User get(String username) {
        return getUser(username);
    }

    @Override
    public void setUsername(String username) {
        this.username = username;
    }

    @Override
    public String getUsername() {
        return username;
    }


    @Override
    public void updateSavedPapers(String username, List<ResearchPaper> papers) {
        final JSONArray savedPapers = new JSONArray();
        for (ResearchPaper paper : papers) {
            final JSONObject savedPaper = new JSONObject();
            savedPaper.put("id", paper.getId());
            savedPaper.put("title", paper.getTitle());
            savedPaper.put("authors", new JSONArray(paper.getAuthors()));
            savedPaper.put("year", paper.getYear());
            savedPaper.put("abstractText", paper.getAbstractText());
            savedPaper.put("url", paper.getUrl());
            savedPapers.put(savedPaper);
        }
        requireUser(username).put("savedPapers", savedPapers);
        writeDocument();
    }

    @Override
    public boolean removeSavedPaper(String username, String paperId) {
        JSONObject user = findUser(username);
        if (user == null) {
            return false;
        }
        JSONArray papers = user.getJSONArray("savedPapers");
        for (int i = 0; i < papers.length(); i++) {
            if (papers.getJSONObject(i).getString("id").equals(paperId)) {
                papers.remove(i);
                writeDocument();
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean updateUserPreferences(String username, List<String> interests,
                                         List<String> institutions) {
        JSONObject user = findUser(username);
        if (user == null) {
            return false;
        }
        user.put("interests", new JSONArray(interests));
        user.put("institutions", new JSONArray(institutions));
        writeDocument();
        return true;
    }

    @Override
    public ContactedProfessor updateContactResponseStatus(String username,
                                                          String professorName,
                                                          String institution,
                                                          boolean responded) {
        JSONObject user = requireUser(username);
        JSONArray professors = user.getJSONArray("contactedProfessors");
        for (int i = 0; i < professors.length(); i++) {
            JSONObject professor = professors.getJSONObject(i);
            if (professor.getString("name").equals(professorName)
                    && professor.getString("institution").equals(institution)) {
                professor.put("responded", responded);
                writeDocument();
                return readContactedProfessor(professor);
            }
        }
        throw new NoSuchElementException("Contacted professor not found: " + professorName);
    }

    private List<ContactedProfessor> readContactedProfessors(JSONArray professors) {
        List<ContactedProfessor> result = new ArrayList<>();
        for (int i = 0; i < professors.length(); i++) {
            result.add(readContactedProfessor(professors.getJSONObject(i)));
        }
        return result;
    }

    private ContactedProfessor readContactedProfessor(JSONObject professor) {
        return new ContactedProfessor(
                professor.getString("id"),
                professor.getString("name"),
                professor.getString("institution"),
                readStrings(professor.getJSONArray("researchAreas")),
                readPapers(professor.getJSONArray("publications")),
                LocalDate.parse(professor.getString("contactedOn")),
                professor.getBoolean("responded")
        );
    }

    private List<ResearchPaper> readPapers(JSONArray papers) {
        List<ResearchPaper> result = new ArrayList<>();
        for (int i = 0; i < papers.length(); i++) {
            JSONObject paper = papers.getJSONObject(i);
            result.add(new ResearchPaper(
                    paper.getString("id"),
                    paper.getString("title"),
                    readStrings(paper.getJSONArray("authors")),
                    paper.getInt("year"),
                    paper.getString("abstractText"),
                    paper.getString("url")
            ));
        }
        return result;
    }

    private List<String> readStrings(JSONArray values) {
        List<String> result = new ArrayList<>();
        for (int i = 0; i < values.length(); i++) {
            result.add(values.getString(i));
        }
        return result;
    }

    @Override
    public boolean existsByName(String username) {
        return existsByUsername(username);
    }

    /**
     * saving contacted professor to user json
     * @param username
     * @param professor
     */
    public void saveContactedProfessor(String username, ContactedProfessor professor) {
        JSONObject user = requireUser(username);

        JSONArray professors = user.getJSONArray("contactedProfessors");

        for (int i = 0; i < professors.length(); i++) {
            if (professors.getJSONObject(i).getString("id").equals(professor.getId())) {
                return;
            }
        }

        JSONObject newProfessor = new JSONObject();

        newProfessor.put("id", professor.getId());
        newProfessor.put("name", professor.getName());
        newProfessor.put("institution", professor.getInstitution());
        newProfessor.put("researchAreas", new JSONArray(professor.getResearchAreas()));
        newProfessor.put("contactedOn", professor.getContactedOn().toString());
        newProfessor.put("responded", professor.hasResponded());

        JSONArray publications = new JSONArray();

        for (ResearchPaper paper : professor.getPublications()) {
            JSONObject publication = new JSONObject();

            publication.put("id", paper.getId());
            publication.put("title", paper.getTitle());
            publication.put("authors", new JSONArray(paper.getAuthors()));
            publication.put("year", paper.getYear());
            publication.put("abstractText", paper.getAbstractText());
            publication.put("url", paper.getUrl());

            publications.put(publication);
        }

        newProfessor.put("publications", publications);

        professors.put(newProfessor);

        writeDocument();
    }

    /**
     * saving contacted professor to user json
     * @param username
     * @param professor
     */
    public void saveContactedProfessor(String username, ContactedProfessor professor) {
        JSONObject user = requireUser(username);

        JSONArray professors = user.getJSONArray("contactedProfessors");

        for (int i = 0; i < professors.length(); i++) {
            if (professors.getJSONObject(i).getString("id").equals(professor.getId())) {
                return;
            }
        }

        JSONObject newProfessor = new JSONObject();

        newProfessor.put("id", professor.getId());
        newProfessor.put("name", professor.getName());
        newProfessor.put("institution", professor.getInstitution());
        newProfessor.put("researchAreas", new JSONArray(professor.getResearchAreas()));
        newProfessor.put("contactedOn", professor.getContactedOn().toString());
        newProfessor.put("responded", professor.hasResponded());

        JSONArray publications = new JSONArray();

        for (ResearchPaper paper : professor.getPublications()) {
            JSONObject publication = new JSONObject();

            publication.put("id", paper.getId());
            publication.put("title", paper.getTitle());
            publication.put("authors", new JSONArray(paper.getAuthors()));
            publication.put("year", paper.getYear());
            publication.put("abstractText", paper.getAbstractText());
            publication.put("url", paper.getUrl());

            publications.put(publication);
        }

        newProfessor.put("publications", publications);

        professors.put(newProfessor);

        writeDocument();
    }
}


