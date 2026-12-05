package use_case.UserProfile;

import java.util.List;

/** Immutable output data describing a paper saved to a user's profile. */
public class SavedPaperOutputData {

    private final String id;
    private final String title;
    private final List<String> authors;
    private final int year;
    private final String abstractText;
    private final String url;

    /**
     * Creates output data for a saved paper.
     *
     * @param id paper identifier
     * @param title paper title
     * @param authors paper authors
     * @param year publication year
     * @param abstractText paper abstract
     * @param url paper URL
     */
    public SavedPaperOutputData(String id, String title, List<String> authors, int year,
                                String abstractText, String url) {
        this.id = id;
        this.title = title;
        this.authors = List.copyOf(authors);
        this.year = year;
        this.abstractText = abstractText;
        this.url = url;
    }

    /** Returns the paper identifier. */
    public String getId() {
        return id;
    }

    /** Returns the paper title. */
    public String getTitle() {
        return title;
    }

    /** Returns the paper authors. */
    public List<String> getAuthors() {
        return authors;
    }

    /** Returns the paper's publication year. */
    public int getYear() {
        return year;
    }

    /** Returns the paper abstract. */
    public String getAbstractText() {
        return abstractText;
    }

    /** Returns the paper URL. */
    public String getUrl() {
        return url;
    }
}
