package app;

import data_access.CourseAPI;
import data_access.InMemoryGraduationProgressDataAccessObject;
import data_access.ProgramRequirementsLoader;
import data_access.SqliteCourseDataAccessObject;
import data_access.SqliteUserDataAccessObject;
import data_access.TimetablePdfDataAccessObject;
import entity.CourseCompletionRequirement;
import entity.LaterYearRequirements;
import entity.Program;
import entity.ProgramType;
import interface_adapter.ViewManagerModel;
import interface_adapter.course_plan.CoursePlanViewModel;
import interface_adapter.course_plan.export_timetable_pdf.ExportTimetablePdfController;
import interface_adapter.course_plan.export_timetable_pdf.ExportTimetablePdfPresenter;
import interface_adapter.course_plan.add_course.AddCourseController;
import interface_adapter.course_plan.add_course.AddCoursePresenter;
import interface_adapter.course_plan.delete_course.DeleteCourseController;
import interface_adapter.course_plan.delete_course.DeleteCoursePresenter;
import interface_adapter.course_plan.search_course.SearchCourseController;
import interface_adapter.course_plan.search_course.SearchCoursePresenter;
import interface_adapter.course_plan.update_course_status.UpdateCourseStatusController;
import interface_adapter.course_plan.update_course_status.UpdateCourseStatusPresenter;
import interface_adapter.login.LoginController;
import interface_adapter.login.LoginPresenter;
import interface_adapter.login.LoginViewModel;
import interface_adapter.signup.SignupController;
import interface_adapter.signup.SignupPresenter;
import interface_adapter.signup.SignupViewModel;
import interface_adapter.track_graduation_progress.TrackGraduationProgressController;
import interface_adapter.track_graduation_progress.TrackGraduationProgressPresenter;
import interface_adapter.track_graduation_progress.TrackGraduationProgressViewModel;
import java.awt.CardLayout;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.WindowConstants;
import use_case.add_course.AddCourseInteractor;
import use_case.delete_course.DeleteCourseInteractor;
import use_case.export_timetable_pdf.ExportTimetablePdfInteractor;
import use_case.login.LoginInteractor;
import use_case.search_course.SearchCourseInteractor;
import use_case.signup.SignupInteractor;
import use_case.track_graduation_progress.TrackGraduationProgressInteractor;
import use_case.update_course_status.UpdateCourseStatusInteractor;
import view.CoursePlanView;
import view.LoginView;
import view.SignupView;
import view.TrackGraduationProgressView;

/**
 * Assembles the Swing views and connects them to their use cases.
 */
public class AppBuilder {

  private static final String DATABASE_PATH = "users.db";

  private final CardLayout cardLayout;
  private final JPanel rootPanel;
  private final ViewManagerModel viewManagerModel;
  private final SqliteCourseDataAccessObject dataAccess;

  private final SqliteUserDataAccessObject userDataAccess;

  private CoursePlanView coursePlanView;
  private CoursePlanViewModel coursePlanViewModel;
  private LoginView loginView;
  private LoginViewModel loginViewModel;
  private SignupView signupView;
  private SignupViewModel signupViewModel;

  public AppBuilder() {
    cardLayout = new CardLayout();
    rootPanel = new JPanel(cardLayout);
    viewManagerModel = new ViewManagerModel();
    viewManagerModel.addPropertyChangeListener(evt ->
      cardLayout.show(rootPanel, (String) evt.getNewValue())
    );
    dataAccess = new SqliteCourseDataAccessObject(DATABASE_PATH);
    userDataAccess = new SqliteUserDataAccessObject(DATABASE_PATH);
  }

  public AppBuilder addLoginView() {
    loginViewModel = new LoginViewModel();
    return this;
  }

  public AppBuilder addSignupView() {
    signupViewModel = new SignupViewModel();
    return this;
  }

  public AppBuilder addCoursePlanView() {
    coursePlanViewModel = new CoursePlanViewModel();
    final ExportTimetablePdfPresenter exportPresenter =
      new ExportTimetablePdfPresenter(coursePlanViewModel);
    final ExportTimetablePdfInteractor exportInteractor =
      new ExportTimetablePdfInteractor(
        dataAccess,
        new TimetablePdfDataAccessObject(),
        exportPresenter
      );
    final ExportTimetablePdfController exportController =
      new ExportTimetablePdfController(exportInteractor);
    coursePlanView = new CoursePlanView(coursePlanViewModel, exportController);

    rootPanel.add(coursePlanView, CoursePlanViewModel.VIEW_NAME);
    return this;
  }

  public AppBuilder addLoginUseCase() {
    final LoginPresenter presenter = new LoginPresenter(
      loginViewModel,
      viewManagerModel
    );

    final LoginInteractor interactor = new LoginInteractor(
      userDataAccess,
      presenter
    );

    final LoginController controller = new LoginController(
      interactor,
      viewManagerModel
    );

    loginView = new LoginView(loginViewModel, controller);
    rootPanel.add(loginView, LoginViewModel.VIEW_NAME);

    return this;
  }

  public AppBuilder addSignupUseCase() {
    final SignupPresenter presenter = new SignupPresenter(
      signupViewModel,
      loginViewModel,
      viewManagerModel
    );

    final SignupInteractor interactor = new SignupInteractor(
      userDataAccess,
      presenter
    );

    final SignupController controller = new SignupController(
      interactor,
      viewManagerModel
    );

    signupView = new SignupView(signupViewModel, controller);
    rootPanel.add(signupView, SignupViewModel.VIEW_NAME);

    return this;
  }

  /**
   * Connects the course plan view to the user's saved plan storage, and shows that plan
   * after each login.
   *
   * @return this builder
   */
  public AppBuilder addAddCourseUseCase() {
    final AddCoursePresenter presenter = new AddCoursePresenter(
      coursePlanViewModel
    );

    final AddCourseInteractor interactor = new AddCourseInteractor(
      dataAccess,
      presenter
    );

    final AddCourseController controller = new AddCourseController(interactor);

    coursePlanView.setAddCourseController(controller);

    loginViewModel.addPropertyChangeListener(evt -> {
      final String username = loginViewModel.getLoggedInUser();
      if (!username.isEmpty()) {
        controller.loadCoursePlan(username);
      }
    });

    return this;
  }

  /**
   * Connects the course plan view to the U of T course catalog.
   *
   * @return this builder
   */
  public AppBuilder addSearchCourseUseCase() {
    final SearchCoursePresenter searchPresenter = new SearchCoursePresenter(
      coursePlanViewModel,
      SwingUtilities::invokeLater
    );

    final SearchCourseInteractor searchInteractor = new SearchCourseInteractor(
      new CourseAPI(),
      searchPresenter
    );

    final SearchCourseController searchController = new SearchCourseController(
      searchInteractor
    );

    coursePlanView.setSearchCourseController(searchController);

    return this;
  }

  /**
   * Connects course status changes to the shared plan and its view model.
   *
   * @return this builder
   */
  public AppBuilder addUpdateCourseStatusUseCase() {
    final UpdateCourseStatusPresenter presenter =
      new UpdateCourseStatusPresenter(coursePlanViewModel);
    final UpdateCourseStatusInteractor interactor =
      new UpdateCourseStatusInteractor(dataAccess, presenter);
    coursePlanView.setUpdateCourseStatusController(
      new UpdateCourseStatusController(interactor)
    );
    return this;
  }

  /**
   * Connects course deletion to the same plan storage used to add courses.
   *
   * @return this builder
   */
  public AppBuilder addDeleteCourseUseCase() {
    final DeleteCoursePresenter presenter = new DeleteCoursePresenter(
      coursePlanViewModel
    );
    final DeleteCourseInteractor interactor = new DeleteCourseInteractor(
      dataAccess,
      presenter
    );
    final DeleteCourseController controller = new DeleteCourseController(
      interactor
    );

    coursePlanView.setDeleteCourseController(controller);
    return this;
  }

  /**
   * Connects the graduation progress view to the shared course plan.
   *
   * @return this builder
   */
  public AppBuilder addTrackGraduationProgressUseCase() {
    final String degreeId = "HBSC";
    final String programId = "ASMAJ1689";

    final ProgramRequirementsLoader loader = new ProgramRequirementsLoader();
    final List<CourseCompletionRequirement> firstYearRequirements;
    final List<CourseCompletionRequirement> requirements;
    final LaterYearRequirements laterYearRequirements;
    try {
      firstYearRequirements = loader.loadFirstYearRequirements(programId);
      requirements = loader.loadSecondYearRequirements(programId);
      laterYearRequirements = loader.loadLaterYearRequirements(programId);
    } catch (IOException e) {
      throw new IllegalStateException(
        "Could not load graduation requirements",
        e
      );
    }

    final Program program = new Program(
      programId,
      "Computer Science Major",
      ProgramType.MAJOR,
      firstYearRequirements,
      requirements,
      laterYearRequirements
    );

    final CourseAPI courseCatalog = new CourseAPI();
    final InMemoryGraduationProgressDataAccessObject graduationDataAccess =
      new InMemoryGraduationProgressDataAccessObject(
        dataAccess.getCoursePlan(),
        Map.of(),
        Map.of(programId, program),
        Set.of(),
        courseId -> {
          try {
            return courseCatalog.findCourseById(courseId);
          } catch (UncheckedIOException e) {
            return Optional.empty();
          }
        }
      );

    final TrackGraduationProgressViewModel viewModel =
      new TrackGraduationProgressViewModel();
    final TrackGraduationProgressPresenter presenter =
      new TrackGraduationProgressPresenter(viewModel, programId);
    final TrackGraduationProgressInteractor interactor =
      new TrackGraduationProgressInteractor(graduationDataAccess, presenter);
    final TrackGraduationProgressController controller =
      new TrackGraduationProgressController(interactor);

    coursePlanView.setGraduationProgressView(
      new TrackGraduationProgressView(
        controller,
        viewModel,
        degreeId,
        programId
      )
    );

    return this;
  }

  /**
   * Creates the application window with the login screen selected.
   *
   * @return the configured application window
   */
  public JFrame build() {
    final JFrame application = new JFrame("Course Planner");

    application.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
    application.setContentPane(rootPanel);
    viewManagerModel.setActiveView(LoginViewModel.VIEW_NAME);

    return application;
  }
}
