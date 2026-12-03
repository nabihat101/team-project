package use_case.UserProfile;

import java.util.List;

public class SavedPaperOutputData {

    private final String id;
    private final String title;
    private final List<String> authors;
    private final int year;
    private final String abstractText;
    private final String url;

    public SavedPaperOutputData(String id, String title, List<String> authors, int year,
                                String abstractText, String url) {
        this.id = id;
        this.title = title;
        this.authors = List.copyOf(authors);
        this.year = year;
        this.abstractText = abstractText;
        this.url = url;
    }

    public String getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public List<String> getAuthors() {
        return authors;
    }

    public int getYear() {
        return year;
    }

    public String getAbstractText() {
        return abstractText;
    }

    public String getUrl() {
        return url;
    }
}
