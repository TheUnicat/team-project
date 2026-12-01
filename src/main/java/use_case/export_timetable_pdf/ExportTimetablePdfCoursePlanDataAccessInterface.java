package use_case.export_timetable_pdf;

import entity.PlannedCourse;

import java.util.List;

public interface ExportTimetablePdfCoursePlanDataAccessInterface {
    List<PlannedCourse> getPlannedCourses();
}
