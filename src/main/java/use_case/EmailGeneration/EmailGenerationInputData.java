package use_case.EmailGeneration;

public class EmailGenerationInputData {

    private final String professorID;
    private final String username;
    private final String emailBrief;

    /**
     *
     * @param professorID the ID of the professor the email is for
     * @param username the user who's generating the email
     * @param emailBrief the user's instruction for the email
     */
    public EmailGenerationInputData(String professorID, String username,
                                    String emailBrief) {
        this.professorID = professorID;
        this.username = username;
        this.emailBrief = emailBrief;
    }

    /**
     *
     * @return the professor ID
     */
    public String getProfessorID() { return professorID; }

    /**
     *
     * @return the username
     */
    public String getUsername() { return username; }

    /**
     *
     * @return the email brief
     */
    public String getEmailBrief() {
        return emailBrief;
    }

}
