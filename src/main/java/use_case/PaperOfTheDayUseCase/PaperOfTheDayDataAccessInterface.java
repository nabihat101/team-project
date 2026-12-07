package use_case.PaperOfTheDayUseCase;

import entities.PaperOfTheDay;
import java.util.List;

/** DAO for the Paper of The Day use case. */
public interface PaperOfTheDayDataAccessInterface {

  /**
   * Recommend today's paper to the user
   *
   * @param username the user's username
   * @return today's paper, or null if it hasn't been picked yet
   */
  PaperOfTheDay getTodaysPaper(String username);

  /**
   * Returns paper identifiers previously recommended to the user.
   *
   * @param username account whose recommendation history is requested
   * @return identifiers of previously recommended papers
   */
  List<String> getPastPaperIds(String username);

  /**
   * Returns the user's research interests.
   *
   * @param username account whose interests are requested
   * @return the user's research interests
   */
  List<String> getInterests(String username);

  /**
   * Saves a paper-of-the-day recommendation.
   *
   * @param paperOfTheDay recommendation to save
   */
  void save(PaperOfTheDay paperOfTheDay);
}
