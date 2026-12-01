package data_access;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;

import entity.User;
import java.io.IOException;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

public class SqliteUserDataAccessObjectTest {

  @Rule
  public TemporaryFolder folder = new TemporaryFolder();

  private SqliteUserDataAccessObject dao;

  @Before
  public void setUp() throws IOException {
    dao = new SqliteUserDataAccessObject(
      folder.newFolder().toPath().resolve("users.db").toString()
    );
  }

  @Test
  public void saveThenGetReturnsSameUser() {
    dao.save(new User("alice", "hash"));

    User loaded = dao.get("alice");
    assertEquals("alice", loaded.getUsername());
    assertEquals("hash", loaded.getPasswordHash());
  }

  @Test
  public void unknownUserIsNotFound() {
    assertNull(dao.get("bob"));
    assertFalse(dao.existsByName("bob"));
  }
}
