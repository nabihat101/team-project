package use_case.professor_pages;
import entities.Professor;

import java.util.List;

/**
 * Output data object that sends prof entity to presenter
 */
public class ProfessorPageOutputData {
    private final String id;
    private final String name;
    private final String institution;
    private final List<String> researchAreas;
    private final List<String> publicationTitles;
    private final List<Integer> publicationYears;
    private final List<String> publicationUrls;
    private final List<String> publicationIds;
    private final List<List<String>> publicationAuthors;
    private final List<String> publicationAbstracts;

    /**
     * Init. fields for class
     * @param id - professor id
     * @param name - professor name
     * @param institution - professor institution
     */
    public ProfessorPageOutputData(String id, String name, String institution,
                                   List<String> researchAreas,
                                   List<String> publicationTitles,
                                   List<Integer> publicationYears,
                                   List<String> publicationUrls,
                                   List<String> publicationIds,
                                   List<List<String>> publicationAuthors,
                                   List<String> publicationAbstracts) {
        this.id = id;
        this.name = name;
        this.institution = institution;
        this.researchAreas = researchAreas;
        this.publicationTitles = publicationTitles;
        this.publicationYears = publicationYears;
        this.publicationUrls = publicationUrls;
        this.publicationIds = publicationIds;
        this.publicationAbstracts = publicationAbstracts;
        this.publicationAuthors = publicationAuthors;
    }

    /**
     * Gets professor id
     * @return id - professor id
     */
    public String getProfessorId() {
        return id;
    }


    /**
     * Gets professor name
     * @return name - professor name
     */
    public String getProfessorName() {
        return name;
    }

    /**
     * Gets professor institution
     * @return institution - professor institution
     */
    public String getProfessorInstitution() {
        return institution;
    }

    /**
     * Gets professor research areas
     * @return research areas
     */
    public List<String> getResearchAreas() {return researchAreas;}

    /**
     * Gets professor publication titles
     * @return titles
     */
    public List<String> getPublicationTitles() {return publicationTitles;}

    /**
     * Gets professor publication years
     * @return years
     */
    public List<Integer> getPublicationYear() {return publicationYears;}

    /**
     * Gets professor publication urls
     * @return urls
     */
    public List<String> getPublicationUrls() {return publicationUrls;}

    /**
     * gets publication ids
     * @return ids
     */
    public List<String> getPublicationIds() {return publicationIds;}

    /**
     * gets publications authors
     * @return authors
     */
    public List<List<String>> getPublicationAuthors() {return publicationAuthors;}

    /**
     * gets publication abstracts
     * @return abstracts
     */
    public List<String> getPublicationAbstracts() {return publicationAbstracts;}

}
