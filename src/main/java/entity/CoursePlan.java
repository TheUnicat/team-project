package entity;

import java.util.ArrayList;
import java.util.List;

/**
 * Holds a student's planned courses across study years and sessions.
 */
public class CoursePlan {
    private final List<PlannedCourse> plannedCourses;

    public CoursePlan() {
        this.plannedCourses = new ArrayList<>();
    }

    public synchronized void addCourse(PlannedCourse plannedCourse) {
        plannedCourses.add(plannedCourse);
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
