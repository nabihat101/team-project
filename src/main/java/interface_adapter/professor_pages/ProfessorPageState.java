package interface_adapter.professor_pages;

import entities.Professor;

import java.util.List;

/**
 * State object that stores info about prof page view
 */
public class ProfessorPageState {
    private String professorId;
    private String professorName;
    private String institution;
    private List<String> researchAreas;

    private List<String> publicationTitles;
    private List<Integer> publicationYears;
    private List<String> publicationUrls;
    private List<String> publicationIds;
    private List<List<String>> publicationAuthors;
    private List<String> publicationAbstracts;
    private String error;

    /**
     * Constructor for creating an empty state
     */
    public ProfessorPageState() {
    }

    /**
     * Constructor for creating copy state
     * @param copy - state
     */
    public ProfessorPageState(ProfessorPageState copy) {
        this.professorId = copy.professorId;
        this.professorName = copy.professorName;
        this.institution = copy.institution;
        this.researchAreas = copy.researchAreas;
        this.publicationTitles = copy.publicationTitles;
        this.publicationYears = copy.publicationYears;
        this.publicationUrls = copy.publicationUrls;
        this.publicationIds = copy.publicationIds;
        this.publicationAuthors = copy.publicationAuthors;
        this.publicationAbstracts = copy.publicationAbstracts;
        this.error = copy.error;
    }


    /**
     * Gets professor id
     * @return id of prof
     */
    public String getProfessorId() {return professorId;}

    /**
     * Sets professor id
     * @param professorId
     */
    public void setProfessorId(String professorId) {
        this.professorId = professorId;
    }

    /**
     * Return professor name
     * @return professor name
     */
    public String getProfessorName() {
        return professorName;
    }

    /**
     * Sets professor name
     * @param professorName
     */
    public void setProfessorName(String professorName) {
        this.professorName = professorName;
    }

    /**
     * Gets institution of professor
     * @return institution
     */
    public String getInstitution() {
        return institution;
    }

    /**
     * Sets institution
     * @param institution
     */
    public void setInstitution(String institution) {
        this.institution = institution;
    }

    /**
     * Gets research areas of professor
     * @return research areas
     */
    public List<String> getResearchAreas() {
        return researchAreas;
    }

    /**
     * Sets research areas
     * @param researchAreas
     */
    public void setResearchAreas(List<String> researchAreas) {
        this.researchAreas = researchAreas;
    }

    /**
     * Gets publication titles
     * @return titles
     */
    public List<String> getPublicationTitles() {
        return publicationTitles;
    }

    /**
     * sets publication titles
     * @param publicationTitles
     */
    public void setPublicationTitles(List<String> publicationTitles) {
        this.publicationTitles = publicationTitles;
    }

    /**
     * gets publication years
     * @return years
     */
    public List<Integer> getPublicationYears() {
        return publicationYears;
    }

    /**
     * sets publication years
     * @param publicationYears
     */
    public void setPublicationYears(List<Integer> publicationYears) {
        this.publicationYears = publicationYears;
    }

    /**
     * gets publication urls
     * @return urls
     */
    public List<String> getPublicationUrls() {
        return publicationUrls;
    }

    /**
     * sets publication urls
     * @param publicationUrls
     */
    public void setPublicationUrls(List<String> publicationUrls) {
        this.publicationUrls = publicationUrls;
    }

    /**
     * Gets publication abstracts
     * @return abstracts
     */
    public List<String> getPublicationAbstracts() {
        return publicationAbstracts;
    }

    /**
     * sets publication abstracts
     * @param publicationAbstracts
     */
    public void setPublicationAbstracts(List<String> publicationAbstracts) {
        this.publicationAbstracts = publicationAbstracts;
    }

    /**
     * Gets publication authors
     * @return authors
     */
    public List<List<String>> getPublicationAuthors() {
        return publicationAuthors;
    }

    /**
     * sets authors
     * @param publicationAuthors
     */
    public void setPublicationAuthors(List<List<String>> publicationAuthors) {
        this.publicationAuthors = publicationAuthors;
    }

    /**
     * gets ids of papers
     * @return ids
     */
    public List<String> getPublicationIds() {
        return publicationIds;
    }

    /**
     * sets ids
     * @param publicationIds
     */
    public void setPublicationIds(List<String> publicationIds) {
        this.publicationIds = publicationIds;
    }

    /**
     * gets error from state
     * @return error
     */
    public String getError() {
        return error;
    }

    /**
     * sets error for state
     * @param error
     */
    public void setError(String error) {
        this.error = error;
    }
}
