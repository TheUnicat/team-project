package use_case.login;

import data_access.SqliteUserDataAccessObject;
import interface_adapter.ViewManagerModel;
import interface_adapter.course_plan.CoursePlanViewModel;
import interface_adapter.login.LoginPresenter;
import interface_adapter.login.LoginViewModel;
import interface_adapter.signup.SignupPresenter;
import interface_adapter.signup.SignupViewModel;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;
import use_case.signup.SignupInputData;
import use_case.signup.SignupInteractor;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

public class LoginPersistenceTest {
    private static final String USERNAME = "alice";
    private static final String PASSWORD = "CoursePlanner123";

    @Rule
    public final TemporaryFolder folder = new TemporaryFolder();

    private final LoginViewModel loginViewModel = new LoginViewModel();
    private final ViewManagerModel viewManagerModel = new ViewManagerModel();
    private LoginInteractor login;

    @Before
    public void registerAccountAndReopenDatabase() {
        final String databasePath = folder.getRoot().toPath().resolve("users.db").toString();
        final SqliteUserDataAccessObject registrationDao = new SqliteUserDataAccessObject(databasePath);
        final SignupViewModel signupViewModel = new SignupViewModel();
        final SignupInteractor signup = new SignupInteractor(registrationDao,
                new SignupPresenter(signupViewModel, loginViewModel, viewManagerModel));

        signup.execute(new SignupInputData(USERNAME, PASSWORD, PASSWORD));

        assertEquals("", signupViewModel.getErrorMessage());
        assertEquals(USERNAME, loginViewModel.getUsername());
        assertEquals(LoginViewModel.VIEW_NAME, viewManagerModel.getActiveView());

        final SqliteUserDataAccessObject reopenedDao = new SqliteUserDataAccessObject(databasePath);
        login = new LoginInteractor(reopenedDao, new LoginPresenter(loginViewModel, viewManagerModel));
    }

    @Test
    public void registeredUserCanLogInAfterReopeningDatabase() {
        login.execute(new LoginInputData(USERNAME, PASSWORD));

        assertEquals(USERNAME, loginViewModel.getLoggedInUser());
        assertEquals("", loginViewModel.getErrorMessage());
        assertEquals(CoursePlanViewModel.VIEW_NAME, viewManagerModel.getActiveView());
    }

    @Test
    public void wrongPasswordKeepsRegisteredUserOnLoginScreen() {
        login.execute(new LoginInputData(USERNAME, "wrong-password"));

        assertEquals("", loginViewModel.getLoggedInUser());
        assertFalse(loginViewModel.getErrorMessage().isEmpty());
        assertEquals(LoginViewModel.VIEW_NAME, viewManagerModel.getActiveView());
    }
}
