package data_access;

import entity.CourseSession;
import entity.PlannedCourse;
import java.io.IOException;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class SqliteCourseDataAccessObjectTest {
  @Rule
  public TemporaryFolder temporaryFolder = new TemporaryFolder();

  @Test
  public void rejectsDuplicatePlacementsAfterReloadingThePlan() throws IOException {
    final String path = temporaryFolder.newFile("course-plan.db").getPath();
    final PlannedCourse fall = new PlannedCourse("CSC207H1", 2, CourseSession.FALL);
    final SqliteCourseDataAccessObject first = new SqliteCourseDataAccessObject(path);
    first.loadCoursePlan("alice");
    assertTrue(first.save(fall));

    final SqliteCourseDataAccessObject reopened = new SqliteCourseDataAccessObject(path);
    assertEquals(1, reopened.loadCoursePlan("alice").size());
    assertFalse(reopened.save(new PlannedCourse("csc207h1", 2, CourseSession.FALL)));
    assertTrue(reopened.save(new PlannedCourse("CSC207H1", 2, CourseSession.WINTER)));
    assertEquals(2, reopened.loadCoursePlan("alice").size());

    assertTrue(reopened.loadCoursePlan("bob").isEmpty());
    assertTrue(reopened.save(fall));
    assertEquals(2, reopened.loadCoursePlan("alice").size());
  }
}
