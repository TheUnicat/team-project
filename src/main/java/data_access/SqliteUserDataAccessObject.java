package data_access;

import entity.User;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import use_case.login.LoginUserDataAccessInterface;
import use_case.signup.SignupUserDataAccessInterface;

/**
 * Stores users in a SQLite database file so accounts survive restarts.
 */
public class SqliteUserDataAccessObject
  implements LoginUserDataAccessInterface, SignupUserDataAccessInterface
{

  private final String url;

  /**
   * Opens (or creates) the database at the given path.
   *
   * @param path the SQLite file path, e.g. "users.db"
   */
  public SqliteUserDataAccessObject(String path) {
    this.url = "jdbc:sqlite:" + path;
    try (Connection conn = DriverManager.getConnection(url)) {
      conn
        .createStatement()
        .execute(
          "CREATE TABLE IF NOT EXISTS users (username TEXT PRIMARY KEY, password_hash TEXT NOT NULL)"
        );
    } catch (SQLException ex) {
      throw new IllegalStateException(ex);
    }
  }

  @Override
  public boolean existsByName(String username) {
    return get(username) != null;
  }

  @Override
  public User get(String username) {
    try (
      Connection conn = DriverManager.getConnection(url);
      PreparedStatement stmt = conn.prepareStatement(
        "SELECT password_hash FROM users WHERE username = ?"
      )
    ) {
      stmt.setString(1, username);
      try (ResultSet rs = stmt.executeQuery()) {
        return rs.next() ? new User(username, rs.getString(1)) : null;
      }
    } catch (SQLException ex) {
      throw new IllegalStateException(ex);
    }
  }

  @Override
  public void save(User user) {
    try (
      Connection conn = DriverManager.getConnection(url);
      PreparedStatement stmt = conn.prepareStatement(
        "INSERT OR REPLACE INTO users (username, password_hash) VALUES (?, ?)"
      )
    ) {
      stmt.setString(1, user.getUsername());
      stmt.setString(2, user.getPasswordHash());
      stmt.executeUpdate();
    } catch (SQLException ex) {
      throw new IllegalStateException(ex);
    }
  }
}
