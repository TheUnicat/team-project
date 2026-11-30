package interface_adapter.login;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import interface_adapter.ViewManagerModel;
import interface_adapter.course_plan.CoursePlanViewModel;
import org.junit.Before;
import org.junit.Test;
import use_case.login.LoginOutputData;

public class LoginPresenterTest {

  private LoginViewModel loginViewModel;
  private ViewManagerModel viewManagerModel;
  private LoginPresenter presenter;
  private boolean loginViewNotified;

  @Before
  public void setUp() {
    loginViewModel = new LoginViewModel();
    viewManagerModel = new ViewManagerModel();
    viewManagerModel.setActiveView(LoginViewModel.VIEW_NAME);
    presenter = new LoginPresenter(loginViewModel, viewManagerModel);
    loginViewNotified = false;
    loginViewModel.addPropertyChangeListener(evt -> loginViewNotified = true);
  }

  @Test
  public void successShowsLoggedInUserAndSwitchesToCoursePlan() {
    loginViewModel.setErrorMessage("old error");
    loginViewModel.setInfoMessage("old info");

    presenter.prepareSuccessView(new LoginOutputData("alice"));

    assertEquals("alice", loginViewModel.getUsername());
    assertEquals("alice", loginViewModel.getLoggedInUser());
    assertEquals("", loginViewModel.getErrorMessage());
    assertEquals("", loginViewModel.getInfoMessage());
    assertTrue(loginViewNotified);
    assertEquals(
      CoursePlanViewModel.VIEW_NAME,
      viewManagerModel.getActiveView()
    );
  }

  @Test
  public void failureShowsErrorAndStaysOnLoginView() {
    loginViewModel.setInfoMessage("old info");
    loginViewModel.setLoggedInUser("alice");

    presenter.prepareFailView("Incorrect username or password.");

    assertEquals(
      "Incorrect username or password.",
      loginViewModel.getErrorMessage()
    );
    assertEquals("", loginViewModel.getInfoMessage());
    assertEquals("", loginViewModel.getLoggedInUser());
    assertTrue(loginViewNotified);
    assertEquals(LoginViewModel.VIEW_NAME, viewManagerModel.getActiveView());
  }
}
