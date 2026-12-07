package use_case.RankedProfessorCase;

import java.util.List;

/** The output data for the Ranked Professors use case. */
public class RankedProfessorOutputData {

  private final List<RankedProfessorEntry> professors; // best match first
  private final List<String> topicsUsed;
  private final List<String> locationsUsed;

  /**
   * Creates output data for ranked professors.
   *
   * @param professors ranked professor entries
   * @param topicsUsed topics used to rank professors
   * @param locationsUsed locations used to filter professors
   */
  public RankedProfessorOutputData(
      List<RankedProfessorEntry> professors, List<String> topicsUsed, List<String> locationsUsed) {
    this.professors = List.copyOf(professors);
    this.topicsUsed = List.copyOf(topicsUsed);
    this.locationsUsed = List.copyOf(locationsUsed);
  }

  public List<RankedProfessorEntry> getProfessors() {
    return professors;
  }

  public List<String> getTopicsUsed() {
    return topicsUsed;
  }

  public List<String> getLocationsUsed() {
    return locationsUsed;
  }
}
