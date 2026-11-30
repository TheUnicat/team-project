package data_access;

import entity.CoursePlan;
import entity.CourseStatus;
import entity.PlannedCourse;
import use_case.add_course.AddCourseDataAccessInterface;
import use_case.update_course_status.UpdateCourseStatusDataAccessInterface;

public class InMemoryCourseDataAccessObject
        implements AddCourseDataAccessInterface, UpdateCourseStatusDataAccessInterface {

    private final CoursePlan coursePlan = new CoursePlan();

    @Override
    public void save(PlannedCourse plannedCourse) {
        coursePlan.addCourse(plannedCourse);
    }

    /** {@inheritDoc} */
    @Override
    public boolean updateCourseStatus(int courseIndex, CourseStatus status) {
        return coursePlan.updateCourseStatus(courseIndex, status);
    }

    public CoursePlan getCoursePlan() {
        return coursePlan;
    }
}
