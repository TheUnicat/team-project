package data_access;

import entity.CourseSession;
import entity.CourseStatus;
import entity.PlannedCourse;
import java.io.IOException;
import java.util.List;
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

  @Test
  public void restoresCourseOrderAndDetailsAfterReopeningDatabase() throws IOException {
    final String path = temporaryFolder.newFile("saved-plan.db").getPath();
    final SqliteCourseDataAccessObject original = new SqliteCourseDataAccessObject(path);
    original.loadCoursePlan("alice");
    assertTrue(original.save(new PlannedCourse("MAT237Y1", 3, CourseSession.FALL_WINTER)));
    assertTrue(original.save(new PlannedCourse("CSC207H1", 2, CourseSession.WINTER)));

    final SqliteCourseDataAccessObject reopened = new SqliteCourseDataAccessObject(path);
    final List<PlannedCourse> restored = reopened.loadCoursePlan("alice");

    assertEquals(2, restored.size());
    assertCourse(restored.get(0), "MAT237Y1", 3, CourseSession.FALL_WINTER, CourseStatus.PLANNED);
    assertCourse(restored.get(1), "CSC207H1", 2, CourseSession.WINTER, CourseStatus.PLANNED);
  }

  @Test
  public void persistsStatusChangesAndDeletionsForOnlyTheActiveUser() throws IOException {
    final String path = temporaryFolder.newFile("separate-plans.db").getPath();
    final SqliteCourseDataAccessObject original = new SqliteCourseDataAccessObject(path);
    final PlannedCourse sharedCourse = new PlannedCourse("CSC207H1", 2, CourseSession.FALL);
    original.loadCoursePlan("alice");
    assertTrue(original.save(sharedCourse));
    assertTrue(original.save(new PlannedCourse("MAT237Y1", 3, CourseSession.WINTER)));

    original.loadCoursePlan("bob");
    assertTrue(original.save(sharedCourse));
    original.loadCoursePlan("alice");
    assertTrue(original.updateCourseStatus(0, CourseStatus.COMPLETED));
    assertTrue(original.deleteCourseAt(1).isPresent());

    final SqliteCourseDataAccessObject reopened = new SqliteCourseDataAccessObject(path);
    final List<PlannedCourse> alicePlan = reopened.loadCoursePlan("alice");
    final List<PlannedCourse> bobPlan = reopened.loadCoursePlan("bob");

    assertEquals(1, alicePlan.size());
    assertCourse(alicePlan.get(0), "CSC207H1", 2, CourseSession.FALL, CourseStatus.COMPLETED);
    assertEquals(1, bobPlan.size());
    assertCourse(bobPlan.get(0), "CSC207H1", 2, CourseSession.FALL, CourseStatus.PLANNED);
  }

  private static void assertCourse(PlannedCourse course, String id, int year,
                                   CourseSession session, CourseStatus status) {
    assertEquals(id, course.getCourseId());
    assertEquals(year, course.getStudyYear());
    assertEquals(session, course.getSession());
    assertEquals(status, course.getStatus());
  }
}
