package app;

import data_access.PaperOfTheDayDataObject;
import data_access.PaperSearchDataObject;
import data_access.ProfessDataObject;
import data_access.RankedProfessorDAO;
import data_access.UserProfileDataAccessObject;
import data_access.EmailGenerationDataAccessObject;
//import data_access.loginDataObject;
import interface_adapter.PaperOfTheDay.PaperOfTheDayController;
import interface_adapter.PaperOfTheDay.PaperOfTheDayPresenter;
import interface_adapter.PaperOfTheDay.PaperOfTheDayViewModel;
import interface_adapter.ViewManagerModel;
import interface_adapter.login.LoginController;
import interface_adapter.login.LoginPresenter;
import interface_adapter.login.LoginViewModel;
import interface_adapter.professor_pages.ProfessorPageController;
import interface_adapter.professor_pages.ProfessorPagePresenter;
import interface_adapter.professor_pages.ProfessorPageViewModel;
import interface_adapter.rankedProf.RankedProfessorController;
import interface_adapter.rankedProf.RankedProfessorPresenter;
import interface_adapter.rankedProf.RankedProfessorState;
import interface_adapter.rankedProf.RankedProfessorViewModel;
import interface_adapter.userprofile.UserProfileController;
import interface_adapter.userprofile.UserProfilePresenter;
import interface_adapter.userprofile.UserProfileViewModel;
import interface_adapter.emailgeneration.EmailGenerationController;
import interface_adapter.emailgeneration.EmailGenerationPresenter;
import interface_adapter.emailgeneration.EmailGenerationViewModel;
import entities.UserFactory;
import interface_adapter.signup.SignupController;
import interface_adapter.signup.SignupPresenter;
import interface_adapter.signup.SignupState;
import interface_adapter.signup.SignupViewModel;
import use_case.signup.SignupInputBoundary;
import use_case.signup.SignupInteractor;
import use_case.signup.SignupOutputBoundary;
import use_case.LoginUseCase.*;
import use_case.PaperOfTheDayUseCase.*;
import use_case.RankedProfessorCase.RankedProfessorInputBoundary;
import use_case.RankedProfessorCase.RankedProfessorInteractor;
import use_case.RankedProfessorCase.RankedProfessorOutputBoundary;
import use_case.UserProfile.*;
import use_case.EmailGeneration.EmailGenerationDataAccessInterface;
import use_case.EmailGeneration.EmailGenerationInputBoundary;
import use_case.EmailGeneration.EmailGenerationInteractor;
import use_case.EmailGeneration.EmailGenerationOutputBoundary;
import use_case.professor_pages.*;
import view.*;

import javax.swing.*;
import java.awt.*;

/**
 * Builds the app by connecting each view to its use case.
 */
public class AppBuilder {

    private JPanel cardPanel = new JPanel();
    private CardLayout cardLayout = new CardLayout();
    private ViewManagerModel viewManagerModel = new ViewManagerModel();
    private ViewManager viewManager = new ViewManager(cardPanel, cardLayout, viewManagerModel);
    private String username;
    private LoginView loginView;
    private LoginViewModel loginViewModel;
    private final UserProfileDataAccessObject userDataAccessObject =
            new UserProfileDataAccessObject();

    private ProfessorPageView professorPageView;
    private ProfessorPageViewModel professorPageViewModel;
    private ProfessorDataAccessInterface professorDataAccessObject;
    private ProfessorPageController professorPageController;
    private EmailGenerationViewModel emailGenerationViewModel;
    private EmailGenerationView emailGenerationView;

    private PaperOfTheDayView paperOfTheDayView;
    private PaperOfTheDayViewModel paperOfTheDayViewModel;

    private SignupView signupView;
    private SignupViewModel signupViewModel;

    private RankedProfessorDAO rankedProfDao;
    private RankedProfessorView rankedProfView;
    private RankedProfessorViewModel rankedProfViewModel;

    private UserProfileView userProfileView;
    private UserProfileViewModel userProfileViewModel;
    private UserProfileDataAccessObject userDAO;
    /**
     * builds components of application together
     */
    public AppBuilder() {
        cardPanel.setLayout(cardLayout);
    }

    /**
     * Creates login view
     * @return this AppBuilder
     */
    public AppBuilder addLoginView() {
        loginViewModel = new LoginViewModel();
        loginView = new LoginView(loginViewModel, viewManagerModel);
        cardPanel.add(loginView, LoginViewModel.VIEW_NAME);
        return this;
    }

    /**
     * Creates the login use case and connects it to the view
     * @return this AppBuilder
     */
    public AppBuilder addLoginUseCase() {
        LoginOutputBoundary loginOutputBoundary = new LoginPresenter(loginViewModel, viewManagerModel);
        LoginInputBoundary loginInteractor = new LoginInteractor(userDataAccessObject, loginOutputBoundary);
        LoginController loginController = new LoginController(loginInteractor);
        loginView.setLoginController(loginController);
        return this;
    }

    /**
     * Creates the professor page view.
     * @return this AppBuilder
     */
    public AppBuilder addProfessorPageView() {
        professorPageViewModel = new ProfessorPageViewModel();
        professorPageView = new ProfessorPageView(professorPageViewModel, viewManagerModel);
        cardPanel.add(professorPageView, ProfessorPageViewModel.VIEW_NAME);
        return this;
    }

    /**
     * Creates the signup view.
     * @return this AppBuilder
     */
    public AppBuilder addSignupView() {
        signupViewModel = new SignupViewModel();
        signupView = new SignupView(signupViewModel);
        cardPanel.add(signupView, SignupViewModel.VIEW_NAME);
        return this;
    }

    /**
     * Creates the signup use case and connects it to the view.
     * @return this AppBuilder
     */
    public AppBuilder addSignupUseCase() {
        SignupOutputBoundary presenter = new SignupPresenter(signupViewModel, viewManagerModel);
        SignupInputBoundary interactor =
                new SignupInteractor(userDataAccessObject, presenter, new UserFactory());
        signupView.setSignupController(new SignupController(interactor));

        loadSignupOptions(getRankedProfDao());
        return this;
    }

    /** Puts the checkbox options in the signup state, using the same lists as the homepage. */
    private void loadSignupOptions(RankedProfessorDAO dao) {
        final SignupState state = signupViewModel.getState();
        try {
            state.setTopicOptions(dao.getTopicOptions());
            state.setLocationOptions(dao.getLocationOptions());
        }
        catch (RuntimeException exception) {
            state.setError("Couldn't load the research areas. Please restart and try again.");
        }
        signupViewModel.setState(state);
        signupViewModel.notifyStateChanged();
    }

    /**
     * Creates the professor page use case and initializes its objects.
     * @return this AppBuilder
     */
    public AppBuilder addProfessorPageUseCase() {
        ProfessorPageOutputBoundary professorPagePresenter = new ProfessorPagePresenter(professorPageViewModel);
        professorDataAccessObject = new ProfessDataObject();
        ProfessorPageInputBoundary professorPageInteractor =
                new ProfessorPageInteractor(professorDataAccessObject, professorPagePresenter, userDataAccessObject);
        professorPageController = new ProfessorPageController(professorPageInteractor);
        professorPageView.setProfessorPageController(professorPageController);

        // listener so that when we get to this page, we set the username so that when someone wants to click contact prof. button, it works with username
        viewManagerModel.addListener(() -> {
            if (ProfessorPageViewModel.VIEW_NAME.equals(viewManagerModel.getCurrentViewName())) {
                professorPageView.setUsername(userDataAccessObject.getUsername());
            }
        });

        return this;
    }

    /**
     * Creates the email generation use case and connects it to the professor page popup.
     * @return this AppBuilder
     */
    public AppBuilder addEmailGenerationUseCase() {
        emailGenerationViewModel = new EmailGenerationViewModel();
        emailGenerationView = new EmailGenerationView(emailGenerationViewModel);

        EmailGenerationOutputBoundary presenter =
                new EmailGenerationPresenter(emailGenerationViewModel);
        EmailGenerationDataAccessInterface dataAccess =
                new EmailGenerationDataAccessObject(userDataAccessObject, professorDataAccessObject);
        EmailGenerationInputBoundary interactor =
                new EmailGenerationInteractor(dataAccess, presenter);

        emailGenerationView.setEmailGenerationController(
                new EmailGenerationController(interactor));
        professorPageView.setEmailGenerationView(emailGenerationView);
        return this;
    }

    /**
     * Creates the Paper of the Day view.
     * @return this AppBuilder
     */
    public AppBuilder addPaperOfTheDayView() {
        paperOfTheDayViewModel = new PaperOfTheDayViewModel();
        paperOfTheDayView = new PaperOfTheDayView(paperOfTheDayViewModel);
        cardPanel.add(paperOfTheDayView, PaperOfTheDayViewModel.VIEW_NAME);
        return this;
    }

    /**
     * Creates the Paper of the Day use case and connects it to the view.
     * @return this AppBuilder
     */
    public AppBuilder addPaperOfTheDayUseCase() {
        PaperOfTheDayOutputBoundary presenter = new PaperOfTheDayPresenter(paperOfTheDayViewModel);
        PaperOfTheDayDataAccessInterface paperOfTheDayData =
                new PaperOfTheDayDataObject("paper_of_the_day.json", userDataAccessObject);
        PaperSearchInterface paperSearch = new PaperSearchDataObject();
        PaperOfTheDayInputBoundary interactor =
                new PaperOfTheDayInteractor(paperSearch, paperOfTheDayData, presenter);
        paperOfTheDayView.setPaperOfTheDayController(new PaperOfTheDayController(interactor));

        // when the app switches to Paper of the Day, load it for whoever is logged in
        viewManagerModel.addListener(() -> {
            if (PaperOfTheDayViewModel.VIEW_NAME.equals(viewManagerModel.getCurrentViewName())) {
                paperOfTheDayView.loadFor(userDataAccessObject.getUsername());
            }
        });

        paperOfTheDayView.setOnBack(() ->
                viewManagerModel.setCurrentViewName(RankedProfessorViewModel.VIEW_NAME));
        return this;
    }


    /**
     * Creates the Ranked Professor view.
     * @return this AppBuilder
     */
    public AppBuilder addRankedProfPage() {
        rankedProfViewModel = new RankedProfessorViewModel();
        rankedProfView = new RankedProfessorView(rankedProfViewModel, viewManagerModel);
        cardPanel.add(rankedProfView, RankedProfessorViewModel.VIEW_NAME);
        return this;
    }

    /** Creates the OpenAlex DAO the first time it is needed, then reuses it.
     * Added to ranked professor and signup can use the same filer options,
     * instead of recreating. */
    private RankedProfessorDAO getRankedProfDao() {
        if (rankedProfDao == null) {
            rankedProfDao = new RankedProfessorDAO();
        }
        return rankedProfDao;
    }


    /**
     * Creates the Ranked Professor use case and connects it to the view.
     * @return this AppBuilder
     */
    public AppBuilder addRankedProfUseCase() {
        RankedProfessorDAO rankedProfDao = getRankedProfDao();
        RankedProfessorOutputBoundary presenter = new RankedProfessorPresenter(rankedProfViewModel);
        RankedProfessorInputBoundary interactor =
                new RankedProfessorInteractor(userDataAccessObject, rankedProfDao, presenter);

        rankedProfView.setRankedProfessorController(new RankedProfessorController(interactor));
        rankedProfView.setProfessorPageController(professorPageController);

        loadFilterOptions(rankedProfDao);

        // when the app switches to Ranked Professors, load it for whoever is logged in
        viewManagerModel.addListener(() -> {
            if (RankedProfessorViewModel.VIEW_NAME.equals(viewManagerModel.getCurrentViewName())) {
                rankedProfView.loadFor(userDataAccessObject.getUsername());
            }
        });
        return this;
    }

    /** Loads the checkbox options once and puts them in the view model's state. */
    private void loadFilterOptions(RankedProfessorDAO dao) {
        final RankedProfessorState state = rankedProfViewModel.getState();
        try {
            state.setTopicOptions(dao.getTopicOptions());
            state.setLocationOptions(dao.getLocationOptions());
        }
        catch (RuntimeException exception) {
            state.setError("Couldn't load the filter options. Please restart and try again.");
        }
        rankedProfViewModel.setState(state);
        rankedProfViewModel.notifyStateChanged();
    }

    /**
     * Creates the user profile view.
     * @return this AppBuilder
     */
    public AppBuilder addUserProfileView() {
        userProfileViewModel = new UserProfileViewModel();
        userProfileView = new UserProfileView(userProfileViewModel, viewManagerModel);
        cardPanel.add(userProfileView, UserProfileViewModel.VIEW_NAME);
        return this;
    }

    /**
     * Creates the user profile use case and loads the logged-in user's profile
     * when the profile page opens.
     * @return this AppBuilder
     */
    public AppBuilder addUserProfileUseCase() {
        UserProfileDataAccessInterface dataAccess = userDAO;
        UserProfileOutputBoundary presenter = new UserProfilePresenter(userProfileViewModel);
        UserProfileInputBoundary interactor =
                new UserProfileInteractor(userDataAccessObject, presenter);
        UserProfileController controller = new UserProfileController(interactor);
        userProfileView.setUserProfileController(controller);
        userProfileView.setPreferenceOptions(
                rankedProfViewModel.getState().getTopicOptions(),
                rankedProfViewModel.getState().getLocationOptions());
        professorPageView.setUserProfileController(
                controller, userDataAccessObject::getUsername);

        viewManagerModel.addListener(() -> {
            if (UserProfileViewModel.VIEW_NAME.equals(viewManagerModel.getCurrentViewName())) {
                String username = userDataAccessObject.getUsername();
                if (username != null && !username.isBlank()) {
                    controller.execute(username);
                }
            }
        });
        return this;
    }

    /**
     * Creates main application window
     * @return application view
     */
    public JFrame build() {
        JFrame application = new JFrame("CS Research Finder");
        application.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        application.add(cardPanel);

        // start on the login screen
        viewManagerModel.setCurrentViewName(LoginViewModel.VIEW_NAME);

        Dimension screen = Toolkit.getDefaultToolkit().getScreenSize();
        int width = (int) (screen.width * 0.96);
        int height = (int) (screen.height * 0.94);
        application.setMinimumSize(new Dimension(Math.min(760, width), Math.min(560, height)));
        application.setSize(width, height);
        application.setLocationRelativeTo(null);
        return application;
    }
}
