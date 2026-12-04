package use_case.add_course;

import entity.PlannedCourse;
import java.util.List;

public interface AddCourseDataAccessInterface {
  /**
   * Stores a course entry in the user's plan.
   *
   * @param plannedCourse the entry to store
   */
  void save(PlannedCourse plannedCourse);

  /**
   * Makes the given user's saved plan the one that courses are added to, and returns it.
   *
   * @param username the logged-in user
   * @return the user's saved entries in plan order, empty if they have none
   */
  List<PlannedCourse> loadCoursePlan(String username);

  /**
   * Returns the entries already in the current plan, used to reject repeats.
   *
   * @return a copy of the planned entries in plan order
   */
  List<PlannedCourse> getPlannedCourses();
}
