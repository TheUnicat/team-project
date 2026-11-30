package use_case.delete_course;

import entity.PlannedCourse;

import java.util.Optional;

public interface DeleteCourseDataAccessInterface {
    /**
     * Removes one entry at the given zero-based position in the plan.
     *
     * @param courseIndex the position of the entry
     * @return the removed entry, or empty if the position is invalid
     */
    Optional<PlannedCourse> deleteCourseAt(int courseIndex);
}
