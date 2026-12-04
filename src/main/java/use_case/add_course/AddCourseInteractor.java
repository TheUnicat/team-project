package use_case.add_course;

import entity.CourseSession;
import entity.PlannedCourse;
import java.util.ArrayList;
import java.util.List;

/**
 * Adds a course to the plan for the selected study year and session.
 * Rejects a missing course or session, a session that does not match the course's
 * length, and the same course planned twice in the same year and session.
 * The same course in a different term is allowed, so a student can plan a retake.
 */
public class AddCourseInteractor implements AddCourseInputBoundary {

  private final AddCourseDataAccessInterface dataAccess;
  private final AddCourseOutputBoundary presenter;

  /**
   * Creates the add-course use case.
   *
   * @param dataAccess the course plan storage
   * @param presenter the output boundary for the result
   */
  public AddCourseInteractor(
    AddCourseDataAccessInterface dataAccess,
    AddCourseOutputBoundary presenter
  ) {
    this.dataAccess = dataAccess;
    this.presenter = presenter;
  }

  /** {@inheritDoc} */
  @Override
  public void execute(AddCourseInputData inputData) {
    final String courseId = inputData.getCourseId() == null
      ? ""
      : inputData.getCourseId().trim().toUpperCase();
    final int studyYear = inputData.getStudyYear();
    final CourseSession session = inputData.getSession();

    if (courseId.isEmpty()) {
      presenter.prepareFailView("Search for a course before adding it.");
      return;
    }
    if (session == null) {
      presenter.prepareFailView("Choose a session for " + courseId + ".");
      return;
    }

    final Boolean fullYear = isFullYearCode(courseId);
    if (Boolean.TRUE.equals(fullYear) && !session.isFullLength()) {
      presenter.prepareFailView(
        courseId + " is a full-year course. Choose "
          + CourseSession.FALL_WINTER + " or " + CourseSession.SUMMER_FULL + "."
      );
      return;
    }
    if (Boolean.FALSE.equals(fullYear) && session.isFullLength()) {
      presenter.prepareFailView(
        courseId + " is a half-year course. Choose a single term, not " + session + "."
      );
      return;
    }

    for (PlannedCourse existing : dataAccess.getPlannedCourses()) {
      if (
        existing.getCourseId().equals(courseId)
          && existing.getStudyYear() == studyYear
          && existing.getSession() == session
      ) {
        presenter.prepareFailView(
          courseId + " is already planned for Year " + studyYear + ", " + session + "."
        );
        return;
      }
    }

    final PlannedCourse plannedCourse = new PlannedCourse(
      courseId,
      studyYear,
      session
    );

    dataAccess.save(plannedCourse);

    final AddCourseOutputData outputData = new AddCourseOutputData(
      plannedCourse.getCourseId(),
      plannedCourse.getStudyYear(),
      plannedCourse.getSession(),
      plannedCourse.getStatus()
    );

    presenter.prepareSuccessView(outputData);
  }

  /** {@inheritDoc} */
  @Override
  public void loadCoursePlan(String username) {
    if (username == null || username.isBlank()) {
      presenter.prepareFailView("Log in to see your course plan.");
      return;
    }
    final List<AddCourseOutputData> courses = new ArrayList<>();
    for (PlannedCourse course : dataAccess.loadCoursePlan(username)) {
      courses.add(
        new AddCourseOutputData(
          course.getCourseId(),
          course.getStudyYear(),
          course.getSession(),
          course.getStatus()
        )
      );
    }
    presenter.preparePlanLoadedView(courses);
  }

  /**
   * Reads the course length from a UofT code: the 7th character is H for a half-year
   * course (CSC148H1) and Y for a full-year course (MAT137Y1).
   *
   * @param courseId the course code
   * @return true for full-year, false for half-year, null if the code has another format
   */
  private static Boolean isFullYearCode(String courseId) {
    if (courseId.length() < 7) {
      return null;
    }
    final char length = courseId.charAt(6);
    if (length == 'Y') {
      return true;
    }
    if (length == 'H') {
      return false;
    }
    return null;
  }
}
