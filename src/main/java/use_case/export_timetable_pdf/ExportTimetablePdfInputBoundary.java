package use_case.export_timetable_pdf;

import entity.CourseSession;

public interface ExportTimetablePdfInputBoundary {
    default byte[] preparePreview() {
        return preparePreview(TimetableExportScope.ALL);
    }

    default byte[] preparePreview(TimetableExportScope scope) {
        return preparePreview(scope, null, null);
    }

    byte[] preparePreview(TimetableExportScope scope, Integer year, CourseSession session);

    TimetablePdfData summarize(Integer year, CourseSession session);

    void execute(ExportTimetablePdfInputData inputData);
}
