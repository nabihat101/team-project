package use_case.PaperOfTheDayUseCase;

import entities.PaperOfTheDay;
import entities.ResearchPaper;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** tests for PaperOfTheDayInteractor. uses fake daos so we don't touch the json files or the api. */
class PaperOfTheDayInteractorTest {

    private static final int THIS_YEAR = LocalDate.now().getYear();

    /** fake paper of the day dao, everything is just stored in memory. */
    private static class InMemoryPaperOfTheDayData implements PaperOfTheDayDataAccessInterface {
        PaperOfTheDay todaysPaper;
        List<String> pastIds = new ArrayList<>();
        List<String> interests = new ArrayList<>();
        PaperOfTheDay saved;

        @Override
        public PaperOfTheDay getTodaysPaper(String username) {
            return todaysPaper;
        }

        @Override
        public List<String> getPastPaperIds(String username) {
            return pastIds;
        }

        @Override
        public List<String> getInterests(String username) {
            return interests;
        }

        @Override
        public void save(PaperOfTheDay paperOfTheDay) {
            this.saved = paperOfTheDay;
        }
    }

    /** fake search, returns whatever papers we give it (or throws if we tell it to). */
    private static class FakePaperSearch implements PaperSearchInterface {
        List<ResearchPaper> papers = new ArrayList<>();
        boolean shouldFail = false;

        @Override
        public List<ResearchPaper> searchRecent(List<String> interests) {
            if (shouldFail) {
                throw new RuntimeException("api is down");
            }
            return papers;
        }
    }

    /** makes a paper quicker so we don't repeat the long constructor everywhere. */
    private ResearchPaper makePaper(String id, String title, String abstractText, int year) {
        return new ResearchPaper(id, title, List.of("Some Author"), year, abstractText,
                "https://openalex.org/" + id);
    }

    @Test
    void successAlreadyHasTodaysPaperTest() {
        PaperOfTheDayInputData inputData = new PaperOfTheDayInputData("dana");
        InMemoryPaperOfTheDayData paperData = new InMemoryPaperOfTheDayData();

        // dana already got a paper today, so we should just show it again
        ResearchPaper paper = makePaper("W1", "Robot Arms", "about robots", THIS_YEAR);
        paperData.todaysPaper = new PaperOfTheDay(paper, "dana", LocalDate.now(),
                List.of("Matches your interest in Robotics"));

        // search shouldn't even get called here
        PaperSearchInterface search = new PaperSearchInterface() {
            @Override
            public List<ResearchPaper> searchRecent(List<String> interests) {
                fail("Search should not be called if there's already a paper today.");
                return null;
            }
        };

        PaperOfTheDayOutputBoundary successPresenter = new PaperOfTheDayOutputBoundary() {
            @Override
            public void prepareSuccessView(PaperOfTheDayOutputData outputData) {
                assertEquals("Robot Arms", outputData.getTitle());
                assertEquals(List.of("Matches your interest in Robotics"), outputData.getReasons());
            }

            @Override
            public void prepareFailView(String error) {
                fail("Use case failure is unexpected.");
            }
        };

        PaperOfTheDayInputBoundary interactor = new PaperOfTheDayInteractor(search, paperData, successPresenter);
        interactor.execute(inputData);
        assertNull(paperData.saved);
    }

    @Test
    void successTitleMatchBeatsAbstractMatchTest() {
        PaperOfTheDayInputData inputData = new PaperOfTheDayInputData("dana");
        InMemoryPaperOfTheDayData paperData = new InMemoryPaperOfTheDayData();
        paperData.interests = List.of("Robotics");

        // W1 only has robotics in the abstract, W2 has it in the title so W2 should win
        FakePaperSearch search = new FakePaperSearch();
        search.papers = List.of(
                makePaper("W1", "Some Random Paper", "this is about robotics", THIS_YEAR),
                makePaper("W2", "Robotics For Everyone", "nothing here", THIS_YEAR));

        PaperOfTheDayOutputBoundary successPresenter = new PaperOfTheDayOutputBoundary() {
            @Override
            public void prepareSuccessView(PaperOfTheDayOutputData outputData) {
                assertEquals("Robotics For Everyone", outputData.getTitle());
                assertEquals("W2", paperData.saved.getId());
                assertEquals("dana", paperData.saved.getUsername());
            }

            @Override
            public void prepareFailView(String error) {
                fail("Use case failure is unexpected.");
            }
        };

        PaperOfTheDayInputBoundary interactor = new PaperOfTheDayInteractor(search, paperData, successPresenter);
        interactor.execute(inputData);
    }

    @Test
    void successSkipsPastPapersTest() {
        PaperOfTheDayInputData inputData = new PaperOfTheDayInputData("dana");
        InMemoryPaperOfTheDayData paperData = new InMemoryPaperOfTheDayData();
        paperData.interests = List.of("Robotics");
        paperData.pastIds = List.of("W1");

        // W1 would score higher but dana already saw it
        FakePaperSearch search = new FakePaperSearch();
        search.papers = List.of(
                makePaper("W1", "Robotics Best Match", "robotics", THIS_YEAR),
                makePaper("W2", "Another Paper", "nothing", THIS_YEAR));

        PaperOfTheDayOutputBoundary successPresenter = new PaperOfTheDayOutputBoundary() {
            @Override
            public void prepareSuccessView(PaperOfTheDayOutputData outputData) {
                assertEquals("Another Paper", outputData.getTitle());
            }

            @Override
            public void prepareFailView(String error) {
                fail("Use case failure is unexpected.");
            }
        };

        PaperOfTheDayInputBoundary interactor = new PaperOfTheDayInteractor(search, paperData, successPresenter);
        interactor.execute(inputData);
    }

    @Test
    void successNoInterestsPicksNewestTest() {
        PaperOfTheDayInputData inputData = new PaperOfTheDayInputData("dana");
        InMemoryPaperOfTheDayData paperData = new InMemoryPaperOfTheDayData();

        // no interests so only recency counts
        FakePaperSearch search = new FakePaperSearch();
        search.papers = List.of(
                makePaper("W1", "Old Paper", "abstract", THIS_YEAR - 5),
                makePaper("W2", "New Paper", "abstract", THIS_YEAR));

        PaperOfTheDayOutputBoundary successPresenter = new PaperOfTheDayOutputBoundary() {
            @Override
            public void prepareSuccessView(PaperOfTheDayOutputData outputData) {
                assertEquals("New Paper", outputData.getTitle());
            }

            @Override
            public void prepareFailView(String error) {
                fail("Use case failure is unexpected.");
            }
        };

        PaperOfTheDayInputBoundary interactor = new PaperOfTheDayInteractor(search, paperData, successPresenter);
        interactor.execute(inputData);
    }

    @Test
    void successReasonsTest() {
        PaperOfTheDayInputData inputData = new PaperOfTheDayInputData("dana");
        InMemoryPaperOfTheDayData paperData = new InMemoryPaperOfTheDayData();
        paperData.interests = List.of("Robotics", "Databases");

        // only robotics matches, and it came out this year
        FakePaperSearch search = new FakePaperSearch();
        search.papers = List.of(makePaper("W1", "Robotics Paper", "nothing else", THIS_YEAR));

        PaperOfTheDayOutputBoundary successPresenter = new PaperOfTheDayOutputBoundary() {
            @Override
            public void prepareSuccessView(PaperOfTheDayOutputData outputData) {
                assertEquals(List.of("Matches your interest in Robotics", "Published this year"),
                        outputData.getReasons());
            }

            @Override
            public void prepareFailView(String error) {
                fail("Use case failure is unexpected.");
            }
        };

        PaperOfTheDayInputBoundary interactor = new PaperOfTheDayInteractor(search, paperData, successPresenter);
        interactor.execute(inputData);
    }

    @Test
    void successOlderPaperReasonsTest() {
        PaperOfTheDayInputData inputData = new PaperOfTheDayInputData("dana");
        InMemoryPaperOfTheDayData paperData = new InMemoryPaperOfTheDayData();
        paperData.interests = List.of("Robotics");

        // older paper shouldn't get the "published this year" reason
        FakePaperSearch search = new FakePaperSearch();
        search.papers = List.of(makePaper("W1", "Robotics Paper", "abstract", THIS_YEAR - 2));

        PaperOfTheDayOutputBoundary successPresenter = new PaperOfTheDayOutputBoundary() {
            @Override
            public void prepareSuccessView(PaperOfTheDayOutputData outputData) {
                assertEquals(List.of("Matches your interest in Robotics"), outputData.getReasons());
            }

            @Override
            public void prepareFailView(String error) {
                fail("Use case failure is unexpected.");
            }
        };

        PaperOfTheDayInputBoundary interactor = new PaperOfTheDayInteractor(search, paperData, successPresenter);
        interactor.execute(inputData);
    }

    @Test
    void failureSearchFailsTest() {
        PaperOfTheDayInputData inputData = new PaperOfTheDayInputData("dana");
        InMemoryPaperOfTheDayData paperData = new InMemoryPaperOfTheDayData();
        paperData.interests = List.of("Robotics");

        // pretend openalex is down
        FakePaperSearch search = new FakePaperSearch();
        search.shouldFail = true;

        PaperOfTheDayOutputBoundary failurePresenter = new PaperOfTheDayOutputBoundary() {
            @Override
            public void prepareSuccessView(PaperOfTheDayOutputData outputData) {
                fail("Use case success is unexpected.");
            }

            @Override
            public void prepareFailView(String error) {
                assertEquals("Couldn't load a paper right now, please try again later.", error);
            }
        };

        PaperOfTheDayInputBoundary interactor = new PaperOfTheDayInteractor(search, paperData, failurePresenter);
        interactor.execute(inputData);
    }

    @Test
    void failureAllPapersSeenTest() {
        PaperOfTheDayInputData inputData = new PaperOfTheDayInputData("dana");
        InMemoryPaperOfTheDayData paperData = new InMemoryPaperOfTheDayData();
        paperData.interests = List.of("Robotics");
        paperData.pastIds = List.of("W1", "W2");

        // dana already saw both papers the search found
        FakePaperSearch search = new FakePaperSearch();
        search.papers = List.of(
                makePaper("W1", "Robotics One", "abstract", THIS_YEAR),
                makePaper("W2", "Robotics Two", "abstract", THIS_YEAR));

        PaperOfTheDayOutputBoundary failurePresenter = new PaperOfTheDayOutputBoundary() {
            @Override
            public void prepareSuccessView(PaperOfTheDayOutputData outputData) {
                fail("Use case success is unexpected.");
            }

            @Override
            public void prepareFailView(String error) {
                assertEquals("No unseen papers found.", error);
            }
        };

        PaperOfTheDayInputBoundary interactor = new PaperOfTheDayInteractor(search, paperData, failurePresenter);
        interactor.execute(inputData);
    }

    @Test
    void failureNoPapersFoundTest() {
        PaperOfTheDayInputData inputData = new PaperOfTheDayInputData("dana");
        InMemoryPaperOfTheDayData paperData = new InMemoryPaperOfTheDayData();
        paperData.interests = List.of("Robotics");

        // search works but finds nothing
        FakePaperSearch search = new FakePaperSearch();
        search.papers = List.of();

        PaperOfTheDayOutputBoundary failurePresenter = new PaperOfTheDayOutputBoundary() {
            @Override
            public void prepareSuccessView(PaperOfTheDayOutputData outputData) {
                fail("Use case success is unexpected.");
            }

            @Override
            public void prepareFailView(String error) {
                assertEquals("No unseen papers found.", error);
            }
        };

        PaperOfTheDayInputBoundary interactor = new PaperOfTheDayInteractor(search, paperData, failurePresenter);
        interactor.execute(inputData);
    }
}