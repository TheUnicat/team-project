package data_access;

import entity.User;
import java.util.HashMap;
import java.util.Map;
import use_case.login.LoginUserDataAccessInterface;
import use_case.signup.SignupUserDataAccessInterface;

/**
 * Test double that stores users in memory only.
 */
public class InMemoryUserDataAccessObject
  implements LoginUserDataAccessInterface, SignupUserDataAccessInterface
{

  private final Map<String, User> users = new HashMap<>();

  @Override
  public boolean existsByName(String username) {
    return users.containsKey(username);
  }

  @Override
  public User get(String username) {
    return users.get(username);
  }

  @Override
  public void save(User user) {
    users.put(user.getUsername(), user);
  }
}
