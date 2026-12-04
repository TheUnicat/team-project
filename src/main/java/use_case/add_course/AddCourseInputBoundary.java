package use_case.add_course;

public interface AddCourseInputBoundary {
  /**
   * Adds a course to the plan for the selected year and session.
   *
   * @param inputData the course ID, study year, and session
   */
  void execute(AddCourseInputData inputData);

  /**
   * Shows the given user's saved plan so they can keep adding to it.
   *
   * @param username the logged-in user
   */
  void loadCoursePlan(String username);
}
