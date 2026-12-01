package use_case.add_course;

import entity.PlannedCourse;

public interface AddCourseDataAccessInterface {
    /**
     * Stores a course entry in the user's plan.
     *
     * @param plannedCourse the entry to store
     */
    void save(PlannedCourse plannedCourse);
}
