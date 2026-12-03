package use_case.UserProfile;

import java.util.List;

public class SavePaperInputData {

    private final String username;
    private final String paperId;
    private final String title;
    private final List <String> authors;
    private final int year;
    private final String abstractText;
    private final String url;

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

    public String getUsername() {
        return username;
    }

    public String getPaperId() {
        return paperId;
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
