package use_case.login;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import data_access.InMemoryUserDataAccessObject;
import entity.User;
import org.junit.Before;
import org.junit.Test;

public class LoginInteractorTest {

  private static final String PASSWORD = "password123";
  private static final String BAD_CREDENTIALS =
    "Incorrect username or password.";

  private RecordingPresenter presenter;
  private LoginInteractor interactor;

  @Before
  public void setUp() {
    final InMemoryUserDataAccessObject userDataAccess =
      new InMemoryUserDataAccessObject();
    userDataAccess.save(User.withPassword("alice", PASSWORD));
    presenter = new RecordingPresenter();
    interactor = new LoginInteractor(userDataAccess, presenter);
  }

  @Test
  public void correctCredentialsSucceed() {
    interactor.execute(new LoginInputData("alice", PASSWORD));

    assertNull(presenter.errorMessage);
    assertEquals("alice", presenter.successData.getUsername());
  }

  @Test
  public void usernameIsTrimmed() {
    interactor.execute(new LoginInputData(" alice ", PASSWORD));

    assertNull(presenter.errorMessage);
    assertEquals("alice", presenter.successData.getUsername());
  }

  @Test
  public void emptyUsernameFails() {
    interactor.execute(new LoginInputData("", PASSWORD));

    assertFailedWith("Please enter a username.");
  }

  @Test
  public void whitespaceOnlyUsernameFails() {
    interactor.execute(new LoginInputData("   ", PASSWORD));

    assertFailedWith("Please enter a username.");
  }

  @Test
  public void nullUsernameFails() {
    interactor.execute(new LoginInputData(null, PASSWORD));

    assertFailedWith("Please enter a username.");
  }

  @Test
  public void unknownUsernameFails() {
    interactor.execute(new LoginInputData("bob", PASSWORD));

    assertFailedWith(BAD_CREDENTIALS);
  }

  @Test
  public void wrongPasswordGivesSameMessageAsUnknownUser() {
    interactor.execute(new LoginInputData("alice", "wrongPassword"));

    assertFailedWith(BAD_CREDENTIALS);
  }

  @Test
  public void nullPasswordFails() {
    interactor.execute(new LoginInputData("alice", null));

    assertFailedWith(BAD_CREDENTIALS);
  }

  private void assertFailedWith(String expectedMessage) {
    assertEquals(expectedMessage, presenter.errorMessage);
    assertNull(presenter.successData);
  }

  private static final class RecordingPresenter implements LoginOutputBoundary {

    private LoginOutputData successData;
    private String errorMessage;

    @Override
    public void prepareSuccessView(LoginOutputData outputData) {
      successData = outputData;
    }

    @Override
    public void prepareFailView(String message) {
      errorMessage = message;
    }
  }
}
