package interface_adapter.course_plan.add_course;

import entity.CourseSession;
import use_case.add_course.AddCourseInputBoundary;
import use_case.add_course.AddCourseInputData;

public class AddCourseController {

  private final AddCourseInputBoundary addCourseInteractor;

  /**
   * Creates the add-course controller.
   *
   * @param addCourseInteractor the add-course input boundary
   */
  public AddCourseController(AddCourseInputBoundary addCourseInteractor) {
    this.addCourseInteractor = addCourseInteractor;
  }

  /**
   * Submits the selected course placement.
   *
   * @param courseId the course ID
   * @param studyYear the selected study year
   * @param session the selected session
   */
  public void execute(String courseId, int studyYear, CourseSession session) {
    final AddCourseInputData inputData = new AddCourseInputData(
      courseId,
      studyYear,
      session
    );
    addCourseInteractor.execute(inputData);
  }

  /**
   * Shows the logged-in user's saved plan.
   *
   * @param username the logged-in user
   */
  public void loadCoursePlan(String username) {
    addCourseInteractor.loadCoursePlan(username);
  }
}
