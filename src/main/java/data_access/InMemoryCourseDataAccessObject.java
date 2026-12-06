package data_access;

import entity.CoursePlan;
import entity.CourseStatus;
import entity.PlannedCourse;
import use_case.add_course.AddCourseDataAccessInterface;
import use_case.export_timetable_pdf.ExportTimetablePdfCoursePlanDataAccessInterface;
import use_case.delete_course.DeleteCourseDataAccessInterface;
import use_case.update_course_status.UpdateCourseStatusDataAccessInterface;
import java.util.List;
import java.util.Optional;

public class InMemoryCourseDataAccessObject
        implements AddCourseDataAccessInterface,
        ExportTimetablePdfCoursePlanDataAccessInterface, 
        DeleteCourseDataAccessInterface,
        UpdateCourseStatusDataAccessInterface {

    private final CoursePlan coursePlan = new CoursePlan();

    @Override
    public boolean save(PlannedCourse plannedCourse) {
        return coursePlan.addCourse(plannedCourse);
    }

    /** {@inheritDoc} */
    @Override
    public boolean updateCourseStatus(int courseIndex, CourseStatus status) {
        return coursePlan.updateCourseStatus(courseIndex, status);
    }

    /** {@inheritDoc} */
    @Override
    public Optional<PlannedCourse> deleteCourseAt(int courseIndex) {
        return coursePlan.removeCourseAt(courseIndex);
    }

    @Override
    public List<PlannedCourse> getPlannedCourses() {
        return coursePlan.getPlannedCourses();
    }

    public CoursePlan getCoursePlan() {
        return coursePlan;
    }
}
