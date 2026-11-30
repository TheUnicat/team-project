package interface_adapter.signup;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import interface_adapter.ViewManagerModel;
import interface_adapter.login.LoginViewModel;
import org.junit.Before;
import org.junit.Test;
import use_case.signup.SignupOutputData;

public class SignupPresenterTest {

  private SignupViewModel signupViewModel;
  private LoginViewModel loginViewModel;
  private ViewManagerModel viewManagerModel;
  private SignupPresenter presenter;
  private boolean signupViewNotified;
  private boolean loginViewNotified;

  @Before
  public void setUp() {
    signupViewModel = new SignupViewModel();
    loginViewModel = new LoginViewModel();
    viewManagerModel = new ViewManagerModel();
    viewManagerModel.setActiveView(SignupViewModel.VIEW_NAME);
    presenter = new SignupPresenter(
      signupViewModel,
      loginViewModel,
      viewManagerModel
    );
    signupViewNotified = false;
    loginViewNotified = false;
    signupViewModel.addPropertyChangeListener(evt -> signupViewNotified = true);
    loginViewModel.addPropertyChangeListener(evt -> loginViewNotified = true);
  }

  @Test
  public void successPrefillsLoginAndSwitchesToLoginView() {
    signupViewModel.setErrorMessage("old error");
    loginViewModel.setErrorMessage("old login error");
    loginViewModel.setLoggedInUser("bob");

    presenter.prepareSuccessView(new SignupOutputData("alice"));

    assertEquals("", signupViewModel.getErrorMessage());
    assertTrue(signupViewNotified);

    assertEquals("alice", loginViewModel.getUsername());
    assertEquals("", loginViewModel.getErrorMessage());
    assertEquals("", loginViewModel.getLoggedInUser());
    assertEquals(
      "Account created. You can log in now.",
      loginViewModel.getInfoMessage()
    );
    assertTrue(loginViewNotified);

    assertEquals(LoginViewModel.VIEW_NAME, viewManagerModel.getActiveView());
  }

  @Test
  public void failureShowsErrorAndStaysOnSignupView() {
    presenter.prepareFailView("That username is already taken.");

    assertEquals(
      "That username is already taken.",
      signupViewModel.getErrorMessage()
    );
    assertTrue(signupViewNotified);
    assertFalse(loginViewNotified);
    assertEquals(SignupViewModel.VIEW_NAME, viewManagerModel.getActiveView());
  }
}
