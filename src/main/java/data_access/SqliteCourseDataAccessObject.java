package data_access;

import entity.CoursePlan;
import entity.CourseSession;
import entity.CourseStatus;
import entity.PlannedCourse;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;
import java.util.Optional;
import use_case.add_course.AddCourseDataAccessInterface;
import use_case.delete_course.DeleteCourseDataAccessInterface;
import use_case.export_timetable_pdf.ExportTimetablePdfCoursePlanDataAccessInterface;
import use_case.update_course_status.UpdateCourseStatusDataAccessInterface;

/**
 * Stores each user's course plan in a SQLite database file so it survives restarts.
 *
 * <p>The plan of the logged-in user is kept in memory as a {@link CoursePlan} (shared with
 * other readers such as graduation progress) and written through to the database on every
 * change.
 */
public class SqliteCourseDataAccessObject
  implements
    AddCourseDataAccessInterface,
    ExportTimetablePdfCoursePlanDataAccessInterface,
    DeleteCourseDataAccessInterface,
    UpdateCourseStatusDataAccessInterface
{

  private final String url;
  private final CoursePlan coursePlan = new CoursePlan();
  private String currentUsername;

  /**
   * Opens (or creates) the database at the given path.
   *
   * @param path the SQLite file path, e.g. "users.db"
   */
  public SqliteCourseDataAccessObject(String path) {
    this.url = "jdbc:sqlite:" + path;
    try (
      Connection conn = DriverManager.getConnection(url);
      Statement stmt = conn.createStatement()
    ) {
      stmt.execute(
        "CREATE TABLE IF NOT EXISTS planned_courses (" +
          "username TEXT NOT NULL, " +
          "position INTEGER NOT NULL, " +
          "course_id TEXT NOT NULL, " +
          "study_year INTEGER NOT NULL, " +
          "session TEXT NOT NULL, " +
          "status TEXT NOT NULL, " +
          "PRIMARY KEY (username, position))"
      );
    } catch (SQLException ex) {
      throw new IllegalStateException(ex);
    }
  }

  /**
   * Switches to the given user and loads their saved plan from the database. Later adds,
   * deletes and status changes are saved for this user.
   *
   * @param username the logged-in user
   * @return the user's saved entries in plan order, empty if they have none
   */
  @Override
  public List<PlannedCourse> loadCoursePlan(String username) {
    this.currentUsername = username;
    coursePlan.clear();
    try (
      Connection conn = DriverManager.getConnection(url);
      PreparedStatement stmt = conn.prepareStatement(
        "SELECT course_id, study_year, session, status FROM planned_courses " +
          "WHERE username = ? ORDER BY position"
      )
    ) {
      stmt.setString(1, username);
      try (ResultSet rs = stmt.executeQuery()) {
        int index = 0;
        while (rs.next()) {
          coursePlan.addCourse(
            new PlannedCourse(
              rs.getString("course_id"),
              rs.getInt("study_year"),
              CourseSession.valueOf(rs.getString("session"))
            )
          );
          final CourseStatus status = CourseStatus.valueOf(
            rs.getString("status")
          );
          if (status != CourseStatus.PLANNED) {
            coursePlan.updateCourseStatus(index, status);
          }
          index++;
        }
      }
    } catch (SQLException ex) {
      throw new IllegalStateException(ex);
    }
    return coursePlan.getPlannedCourses();
  }

  /** {@inheritDoc} */
  @Override
  public boolean save(PlannedCourse plannedCourse) {
    synchronized (coursePlan) {
      final int position = coursePlan.getPlannedCourses().size();
      if (!coursePlan.addCourseIfAbsent(plannedCourse)) {
        return false;
      }
      try {
        persist();
      } catch (IllegalStateException exception) {
        // The database has not saved this placement, so restore the in-memory plan.
        coursePlan.removeCourseAt(position);
        throw exception;
      }
      return true;
    }
  }

  /** {@inheritDoc} */
  @Override
  public boolean updateCourseStatus(int courseIndex, CourseStatus status) {
    final boolean updated = coursePlan.updateCourseStatus(courseIndex, status);
    if (updated) {
      persist();
    }
    return updated;
  }

  /** {@inheritDoc} */
  @Override
  public Optional<PlannedCourse> deleteCourseAt(int courseIndex) {
    final Optional<PlannedCourse> removed = coursePlan.removeCourseAt(
      courseIndex
    );
    if (removed.isPresent()) {
      persist();
    }
    return removed;
  }

  /** Returns the logged-in user's entries in plan order. {@inheritDoc} */
  @Override
  public List<PlannedCourse> getPlannedCourses() {
    return coursePlan.getPlannedCourses();
  }

  /**
   * Returns the logged-in user's plan. The same instance is reused across users, so readers
   * that hold on to it always see the current user's courses.
   *
   * @return the current plan
   */
  public CoursePlan getCoursePlan() {
    return coursePlan;
  }

  /** Replaces the current user's saved rows with the in-memory plan, in one transaction. */
  private void persist() {
    if (currentUsername == null) {
      throw new IllegalStateException("No user is logged in.");
    }
    final List<PlannedCourse> courses = coursePlan.getPlannedCourses();
    try (Connection conn = DriverManager.getConnection(url)) {
      conn.setAutoCommit(false);
      try (
        PreparedStatement delete = conn.prepareStatement(
          "DELETE FROM planned_courses WHERE username = ?"
        );
        PreparedStatement insert = conn.prepareStatement(
          "INSERT INTO planned_courses " +
            "(username, position, course_id, study_year, session, status) " +
            "VALUES (?, ?, ?, ?, ?, ?)"
        )
      ) {
        delete.setString(1, currentUsername);
        delete.executeUpdate();
        for (int i = 0; i < courses.size(); i++) {
          final PlannedCourse course = courses.get(i);
          insert.setString(1, currentUsername);
          insert.setInt(2, i);
          insert.setString(3, course.getCourseId());
          insert.setInt(4, course.getStudyYear());
          insert.setString(5, course.getSession().name());
          insert.setString(6, course.getStatus().name());
          insert.addBatch();
        }
        insert.executeBatch();
        conn.commit();
      } catch (SQLException ex) {
        conn.rollback();
        throw ex;
      }
    } catch (SQLException ex) {
      throw new IllegalStateException(ex);
    }
  }
}
