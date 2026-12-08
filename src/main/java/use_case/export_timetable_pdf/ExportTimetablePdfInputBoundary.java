package use_case.export_timetable_pdf;

import entity.CourseSession;
import entity.CourseStatus;

public interface ExportTimetablePdfInputBoundary {
    default byte[] preparePreview() {
        return preparePreview(null, null, null);
    }

    /** A null filter includes all values for that field. */
    byte[] preparePreview(CourseStatus status, Integer year, CourseSession session);

    TimetablePdfData summarize(Integer year, CourseSession session);

    void execute(ExportTimetablePdfInputData inputData);
}
