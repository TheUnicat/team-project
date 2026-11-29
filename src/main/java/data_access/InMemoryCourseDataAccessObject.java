package data_access;

import entity.CoursePlan;
import entity.PlannedCourse;
import use_case.add_course.AddCourseDataAccessInterface;
import use_case.delete_course.DeleteCourseDataAccessInterface;

import java.util.Optional;

public class InMemoryCourseDataAccessObject
        implements AddCourseDataAccessInterface, DeleteCourseDataAccessInterface {

    private final CoursePlan coursePlan = new CoursePlan();

    @Override
    public void save(PlannedCourse plannedCourse) {
        coursePlan.addCourse(plannedCourse);
    }

    /** {@inheritDoc} */
    @Override
    public Optional<PlannedCourse> deleteCourseAt(int courseIndex) {
        return coursePlan.removeCourseAt(courseIndex);
    }

    public CoursePlan getCoursePlan() {
        return coursePlan;
    }
}
