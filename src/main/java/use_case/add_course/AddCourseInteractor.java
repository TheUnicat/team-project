package use_case.add_course;

import entity.CourseSession;
import entity.PlannedCourse;
import java.util.ArrayList;
import java.util.List;

/**
 * Adds a course to the plan for the selected study year and session.
 */
public class AddCourseInteractor implements AddCourseInputBoundary {

  private static final int MIN_STUDY_YEAR = 1;
  private static final int MAX_STUDY_YEAR = 5;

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
    final String courseId = inputData.getCourseId();
    final int studyYear = inputData.getStudyYear();
    final CourseSession session = inputData.getSession();

    // Validate the request here because callers can bypass the planner's dropdowns.
    if (courseId == null || courseId.isBlank()) {
      presenter.prepareFailView("Select a course to add.");
      return;
    }
    if (studyYear < MIN_STUDY_YEAR || studyYear > MAX_STUDY_YEAR) {
      presenter.prepareFailView(
        "Select a study year from " + MIN_STUDY_YEAR + " to " + MAX_STUDY_YEAR + "."
      );
      return;
    }
    if (session == null) {
      presenter.prepareFailView("Select a session for the course.");
      return;
    }

    final PlannedCourse plannedCourse = new PlannedCourse(
      courseId.strip(),
      studyYear,
      session
    );

    if (!dataAccess.save(plannedCourse)) {
      presenter.prepareFailView(
        plannedCourse.getCourseId() + " is already in your plan for Year " + studyYear + " " + session + "."
      );
      return;
    }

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
}
