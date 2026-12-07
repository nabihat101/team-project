package use_case.UserProfile;

import java.util.List;

/** Input data required to save a paper to a user's profile. */
public class SavePaperInputData {

    private final String username;
    private final String paperId;
    private final String title;
    private final List <String> authors;
    private final int year;
    private final String abstractText;
    private final String url;

    /**
     * Creates input data for saving a paper.
     *
     * @param username user's username
     * @param paperId paper identifier
     * @param title paper title
     * @param authors paper authors
     * @param year publication year
     * @param abstractText paper abstract
     * @param url paper URL
     */
    public SavePaperInputData(String username, String paperId, String title,List<String> authors,
                              int year, String abstractText, String url){
        this.username = username;
        this.paperId = paperId;
        this.title = title;
        this.authors = List.copyOf(authors);
        this.year = year;
        this.abstractText = abstractText;
        this.url = url;
    }

    /**
     * Returns the username of the user saving the paper.
     *
     * @return the user's username
     */
    public String getUsername() {
        return username;
    }

    /**
     * Returns the paper identifier.
     *
     * @return the paper identifier
     */
    public String getPaperId() {
        return paperId;
    }

    /**
     * Returns the paper title.
     *
     * @return the paper title
     */
    public String getTitle() {
        return title;
    }

    /**
     * Returns the paper authors.
     *
     * @return the paper authors
     */
    public List<String> getAuthors() {
        return authors;
    }

    /**
     * Returns the paper's publication year.
     *
     * @return the publication year
     */
    public int getYear() {
        return year;
    }

    /**
     * Returns the paper abstract.
     *
     * @return the paper abstract
     */
    public String getAbstractText() {
        return abstractText;
    }

    /**
     * Returns the paper URL.
     *
     * @return the paper URL
     */
    public String getUrl() {
        return url;
    }


}
