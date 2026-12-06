package use_case.add_course;

import entity.PlannedCourse;

public interface AddCourseDataAccessInterface {
    /**
     * Stores a course entry in the user's plan.
     *
     * @param plannedCourse the entry to store
     * @return false if the same course is already stored for that year and session
     */
    boolean save(PlannedCourse plannedCourse);
}
