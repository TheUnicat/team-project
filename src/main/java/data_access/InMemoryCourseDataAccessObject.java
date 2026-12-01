package data_access;

import entity.CoursePlan;
import entity.CourseStatus;
import entity.PlannedCourse;
import use_case.add_course.AddCourseDataAccessInterface;
import use_case.export_timetable_pdf.ExportTimetablePdfCoursePlanDataAccessInterface;
import use_case.search_course.SearchCourseDataAccessInterface;
import use_case.delete_course.DeleteCourseDataAccessInterface;
import use_case.update_course_status.UpdateCourseStatusDataAccessInterface;

import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

public class InMemoryCourseDataAccessObject
        implements AddCourseDataAccessInterface,
        SearchCourseDataAccessInterface,
        ExportTimetablePdfCoursePlanDataAccessInterface, 
        DeleteCourseDataAccessInterface,
        UpdateCourseStatusDataAccessInterface {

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
