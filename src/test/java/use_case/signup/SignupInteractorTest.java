package use_case.signup;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import data_access.InMemoryUserDataAccessObject;
import entity.User;
import org.junit.Before;
import org.junit.Test;

public class SignupInteractorTest {

  private static final String VALID_PASSWORD = "password123";

  private InMemoryUserDataAccessObject userDataAccess;
  private RecordingPresenter presenter;
  private SignupInteractor interactor;

  @Before
  public void setUp() {
    userDataAccess = new InMemoryUserDataAccessObject();
    presenter = new RecordingPresenter();
    interactor = new SignupInteractor(userDataAccess, presenter);
  }

  @Test
  public void validSignupSavesUserAndReportsSuccess() {
    interactor.execute(
      new SignupInputData("alice", VALID_PASSWORD, VALID_PASSWORD)
    );

    assertNull(presenter.errorMessage);
    assertEquals("alice", presenter.successData.getUsername());
    assertTrue(userDataAccess.existsByName("alice"));
  }

  @Test
  public void usernameIsTrimmedBeforeSaving() {
    interactor.execute(
      new SignupInputData("  alice ", VALID_PASSWORD, VALID_PASSWORD)
    );

    assertEquals("alice", presenter.successData.getUsername());
    assertTrue(userDataAccess.existsByName("alice"));
    assertFalse(userDataAccess.existsByName("  alice "));
  }

  @Test
  public void emptyUsernameFails() {
    interactor.execute(new SignupInputData("", VALID_PASSWORD, VALID_PASSWORD));

    assertFailedWith("Please enter a username.");
  }

  @Test
  public void whitespaceOnlyUsernameFails() {
    interactor.execute(
      new SignupInputData("   ", VALID_PASSWORD, VALID_PASSWORD)
    );

    assertFailedWith("Please enter a username.");
  }

  @Test
  public void nullUsernameFails() {
    interactor.execute(
      new SignupInputData(null, VALID_PASSWORD, VALID_PASSWORD)
    );

    assertFailedWith("Please enter a username.");
  }

  @Test
  public void takenUsernameFailsAndDoesNotOverwrite() {
    final User existing = User.withPassword("alice", "originalPass");
    userDataAccess.save(existing);

    interactor.execute(
      new SignupInputData("alice", VALID_PASSWORD, VALID_PASSWORD)
    );

    assertEquals("That username is already taken.", presenter.errorMessage);
    assertNull(presenter.successData);
    assertEquals(existing, userDataAccess.get("alice"));
  }

  @Test
  public void passwordOneShorterThanMinimumFails() {
    final String shortPassword = "a".repeat(
      SignupInteractor.MIN_PASSWORD_LENGTH - 1
    );

    interactor.execute(
      new SignupInputData("alice", shortPassword, shortPassword)
    );

    assertFailedWith(
      "Password must be at least " +
        SignupInteractor.MIN_PASSWORD_LENGTH +
        " characters."
    );
  }

  @Test
  public void passwordOfExactlyMinimumLengthSucceeds() {
    final String password = "a".repeat(SignupInteractor.MIN_PASSWORD_LENGTH);

    interactor.execute(new SignupInputData("alice", password, password));

    assertNull(presenter.errorMessage);
    assertEquals("alice", presenter.successData.getUsername());
  }

  @Test
  public void nullPasswordFails() {
    interactor.execute(new SignupInputData("alice", null, null));

    assertFailedWith(
      "Password must be at least " +
        SignupInteractor.MIN_PASSWORD_LENGTH +
        " characters."
    );
  }

  @Test
  public void mismatchedPasswordsFail() {
    interactor.execute(
      new SignupInputData("alice", VALID_PASSWORD, "different123")
    );

    assertFailedWith("Passwords don't match.");
  }

  @Test
  public void nullRepeatPasswordFails() {
    interactor.execute(new SignupInputData("alice", VALID_PASSWORD, null));

    assertFailedWith("Passwords don't match.");
  }

  private void assertFailedWith(String expectedMessage) {
    assertEquals(expectedMessage, presenter.errorMessage);
    assertNull(presenter.successData);
    assertFalse(userDataAccess.existsByName("alice"));
  }

  private static final class RecordingPresenter
    implements SignupOutputBoundary
  {

    private SignupOutputData successData;
    private String errorMessage;

    @Override
    public void prepareSuccessView(SignupOutputData outputData) {
      successData = outputData;
    }

    @Override
    public void prepareFailView(String message) {
      errorMessage = message;
    }
  }
}
