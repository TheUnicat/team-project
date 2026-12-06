package use_case.add_course;

import entity.PlannedCourse;
import java.util.List;

public interface AddCourseDataAccessInterface {
  /**
   * Stores a course entry in the user's plan.
   *
   * @param plannedCourse the entry to store
   * @return false if the same course is already stored for that year and session
   */
  boolean save(PlannedCourse plannedCourse);

  /**
   * Makes the given user's saved plan the one that courses are added to, and returns it.
   *
   * @param username the logged-in user
   * @return the user's saved entries in plan order, empty if they have none
   */
  List<PlannedCourse> loadCoursePlan(String username);
}
