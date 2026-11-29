package data_access;

import entities.Professor;
import entities.User;
import use_case.EmailGeneration.EmailGenerationDataAccessInterface;

import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Properties;
import java.util.ArrayList;
import java.util.List;
import use_case.LoginUseCase.LoginDataAccessInterface;
import use_case.LoginUseCase.LoginDataObject;
import use_case.professor_pages.ProfessorDataAccessInterface;

public class EmailGenerationDataAccessObject implements EmailGenerationDataAccessInterface {
    private final OkHttpClient client;
    private final String apiKey;
    private final String model;
    private final LoginDataAccessInterface loginDataAccess;
    private final ProfessorDataAccessInterface professorDataAccess;

    private static final String GROQ_URL =
            "https://api.groq.com/openai/v1/chat/completions";
    private static final MediaType JSON =
            MediaType.get("application/json; charset=utf-8");
    private static final String DEFAULT_MODEL = "openai/gpt-oss-120b";

    /**
     * Creates the DAO using the application's login and professor data access objects.
     */
    public EmailGenerationDataAccessObject() {
        this(new LoginDataObject(), new ProfessDataObject());
    }

    /**
     * Creates the DAO with injected dependencies for reuse and testing.
     *
     * @param loginDataAccess the user data access object
     * @param professorDataAccess the professor data access object
     */
    public EmailGenerationDataAccessObject(
            LoginDataAccessInterface loginDataAccess,
            ProfessorDataAccessInterface professorDataAccess) {
        this.loginDataAccess = loginDataAccess;
        this.professorDataAccess = professorDataAccess;
        this.client = new OkHttpClient();

        Properties properties = loadProperties();
        this.apiKey = properties.getProperty("GROQ_API_KEY", "").trim();
        this.model = properties.getProperty("GROQ_MODEL", DEFAULT_MODEL).trim();

        if (this.apiKey.isEmpty()) {
            throw new RuntimeException(
                    "GROQ_API_KEY is missing from api_key.properties");
        }
    }

    private Properties loadProperties() {
        Properties properties = new Properties();
        Path envFile = Paths.get("api_key.properties");

        try {
            properties.load(Files.newInputStream(envFile));
        }
        catch (IOException exception) {
            throw new RuntimeException("Could not load API key", exception);
        }

        return properties;
    }

    @Override
    public Professor getProfessorByID(String professorID) {
        if (professorID == null || professorID.isBlank()) {
            throw new IllegalArgumentException("Professor ID is required");
        }
        return professorDataAccess.getProfessorById(professorID);
    }

    @Override
    public User getUserByUsername(String username) {
        if (username == null || username.isBlank()) {
            throw new IllegalArgumentException("Username is required");
        }

        User user = loginDataAccess.get(username);
        if (user == null) {
            throw new IllegalArgumentException(
                    "No user found with username: " + username);
        }
        return user;
    }

    @Override
    public List<String> generateEmail(String context, String instruction) {
        if (context == null || context.isBlank()) {
            throw new IllegalArgumentException("Email context is required");
        }
        if (instruction == null || instruction.isBlank()) {
            throw new IllegalArgumentException("Email instruction is required");
        }

        JSONObject systemMessage = new JSONObject();
        systemMessage.put("role", "system");
        systemMessage.put("content",
                "Write a professional, concise cold email. "
                        + "Return the subject on the first line, prefixed by 'Subject:', "
                        + "then a blank line, then the email body.");

        JSONObject userMessage = new JSONObject();
        userMessage.put("role", "user");
        userMessage.put("content",
                "Context:\n" + context + "\n\nInstruction:\n" + instruction);

        JSONObject requestJson = new JSONObject();
        requestJson.put("model", model);
        requestJson.put("messages", new JSONArray()
                .put(systemMessage)
                .put(userMessage));
        requestJson.put("temperature", 0.7);

        RequestBody body = RequestBody.create(
                requestJson.toString(), JSON);
        Request request = new Request.Builder()
                .url(GROQ_URL)
                .addHeader("Authorization", "Bearer " + apiKey)
                .addHeader("Content-Type", "application/json")
                .post(body)
                .build();

        try (Response response = client.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                String errorBody = response.body() == null
                        ? ""
                        : response.body().string();
                throw new IOException(formatGroqError(response.code(), errorBody));
            }

            if (response.body() == null) {
                throw new IOException("Groq returned an empty response");
            }
            return parseEmailResponse(response.body().string());
        }
        catch (IOException exception) {
            throw new RuntimeException(
                    "Groq request failed: " + exception.getMessage(), exception);
        }
    }

    private String formatGroqError(int statusCode, String responseBody) {
        String message = "HTTP " + statusCode;
        if (responseBody == null || responseBody.isBlank()) {
            return "Groq returned " + message;
        }

        try {
            JSONObject error = new JSONObject(responseBody)
                    .optJSONObject("error");
            if (error != null) {
                String details = error.optString("message", "").trim();
                if (!details.isEmpty()) {
                    return "Groq returned " + message + ": " + details;
                }
            }
        }
        catch (JSONException exception) {
            // The status code is still useful if the server response isn't JSON.
        }

        return "Groq returned " + message;
    }

    private List<String> parseEmailResponse(String responseBody) {
        JSONObject root = new JSONObject(responseBody);
        JSONArray choices = root.getJSONArray("choices");

        if (choices.isEmpty()) {
            throw new RuntimeException("Groq returned no generated choices");
        }

        String content = choices.getJSONObject(0)
                .getJSONObject("message")
                .getString("content")
                .trim();

        if (content.isEmpty()) {
            throw new RuntimeException("Groq returned empty email content");
        }

        String[] lines = content.split("\\R", 2);
        String subject = lines[0]
                .replaceFirst("(?i)^\\*{0,2}subject:\\s*", "")
                .trim();
        subject = subject.replaceAll("^\\*{2}|\\*{2}$", "").trim();

        String emailBody = lines.length > 1 ? lines[1].trim() : "";

        List<String> email = new ArrayList<>(2);
        email.add(subject);
        email.add(emailBody);
        return email;
    }
}
