package entity;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Holds a student's planned courses across study years and sessions.
 */
public class CoursePlan {
    private final List<PlannedCourse> plannedCourses;

    public CoursePlan() {
        this.plannedCourses = new ArrayList<>();
    }

    /**
     * Adds a placement unless the same course is already in the same year and session.
     *
     * @param plannedCourse the course placement to add
     * @return whether the placement was added
     */
    public synchronized boolean addCourse(PlannedCourse plannedCourse) {
        // Hold the same lock for the duplicate check and insertion so concurrent adds cannot race.
        for (PlannedCourse course : plannedCourses) {
            if (plannedCourse.getCourseId().equalsIgnoreCase(course.getCourseId())
                    && plannedCourse.getStudyYear() == course.getStudyYear()
                    && plannedCourse.getSession() == course.getSession()) {
                return false;
            }
        }
        plannedCourses.add(plannedCourse);
        return true;
    }

    /**
     * Updates one entry in plan order, even if the course ID appears more than once.
     *
     * @param courseIndex the zero-based position in the plan
     * @param status the new status for the entry
     * @return whether the position was valid
     */
    public boolean updateCourseStatus(int courseIndex, CourseStatus status) {
        if (courseIndex < 0 || courseIndex >= plannedCourses.size()) {
            return false;
        }
        plannedCourses.set(courseIndex, plannedCourses.get(courseIndex).withStatus(status));
        return true;
    }

    /**
     * Removes all plan entries with the given course ID, regardless of session.
     *
     * @param courseId the course ID to remove
     */
    public synchronized void removeCourse(String courseId) {
        plannedCourses.removeIf(
                course -> course.getCourseId()
                        .equals(courseId));
    }

    /**
     * Removes one entry at the given position in the ordered plan.
     *
     * @param courseIndex the zero-based position of the entry
     * @return the removed entry, or empty if the position is invalid
     */
    public synchronized Optional<PlannedCourse> removeCourseAt(int courseIndex) {
        if (courseIndex < 0 || courseIndex >= plannedCourses.size()) {
            return Optional.empty();
        }
        return Optional.of(plannedCourses.remove(courseIndex));
    }

    public synchronized boolean containsCourse(String courseId) {
        for (PlannedCourse course : plannedCourses) {
            if (course.getCourseId().equals(courseId)) {
                return true;
            }
        }

        return false;
    }

    /**
     * Returns a copy of the plan's course list.
     *
     * @return a list that callers can edit independently of the plan
     */
    public synchronized List<PlannedCourse> getPlannedCourses() {
        return new ArrayList<>(plannedCourses);
    }
}
