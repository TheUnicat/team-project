package entity;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class UserTest {

  private static final String PASSWORD = "password123";

  @Test
  public void checkPasswordAcceptsCorrectAndRejectsWrongPassword() {
    final User user = User.withPassword("alice", PASSWORD);

    assertTrue(user.checkPassword(PASSWORD));
    assertFalse(user.checkPassword("wrongPassword"));
  }

  @Test
  public void samePasswordProducesDifferentHashes() {
    final User first = User.withPassword("alice", PASSWORD);
    final User second = User.withPassword("bob", PASSWORD);

    assertNotEquals(first.getPasswordHash(), second.getPasswordHash());
    assertTrue(first.checkPassword(PASSWORD));
    assertTrue(second.checkPassword(PASSWORD));
  }

  @Test
  public void nullPasswordIsRejected() {
    final User user = User.withPassword("alice", PASSWORD);

    assertFalse(user.checkPassword(null));
  }

  @Test
  public void nullStoredHashIsRejected() {
    final User user = new User("alice", null);

    assertFalse(user.checkPassword(PASSWORD));
  }
}
