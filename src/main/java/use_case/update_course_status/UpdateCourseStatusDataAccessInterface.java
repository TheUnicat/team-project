package use_case.update_course_status;

import entity.CourseStatus;

public interface UpdateCourseStatusDataAccessInterface {
    /**
     * Updates a plan entry by its zero-based position.
     *
     * @param courseIndex the position of the entry
     * @param status the new status for the entry
     * @return whether the entry was found and updated
     */
    boolean updateCourseStatus(int courseIndex, CourseStatus status);
}
