package interface_adapter.course_plan.export_timetable_pdf;

import entity.CourseSession;
import entity.CourseStatus;
import use_case.export_timetable_pdf.ExportTimetablePdfInputBoundary;
import use_case.export_timetable_pdf.ExportTimetablePdfInputData;

import use_case.export_timetable_pdf.TimetableExportScope;
import use_case.export_timetable_pdf.TimetablePdfData;

import java.nio.file.Path;
import java.util.List;

public class ExportTimetablePdfController {
    private final ExportTimetablePdfInputBoundary interactor;

    public ExportTimetablePdfController(ExportTimetablePdfInputBoundary interactor) {
        this.interactor = interactor;
    }

    public byte[] preparePreview() {
        return interactor.preparePreview();
    }

    public byte[] preparePlannedPreview() {
        return interactor.preparePreview(TimetableExportScope.PLANNED_ONLY);
    }

    public byte[] prepareCompletedPreview() {
        return interactor.preparePreview(TimetableExportScope.COMPLETED_ONLY);
    }

    public byte[] preparePreview(Integer year, CourseSession session, CourseStatus status) {
        final TimetableExportScope scope = status == null ? TimetableExportScope.ALL
                : status == CourseStatus.PLANNED ? TimetableExportScope.PLANNED_ONLY
                : TimetableExportScope.COMPLETED_ONLY;
        return interactor.preparePreview(scope, year, session);
    }

    public List<String> scopeLabels(Integer year, CourseSession session) {
        final TimetablePdfData summary = interactor.summarize(year, session);
        return List.of(
                "All courses (" + summary.getRows().size() + ")",
                "Planned only (" + summary.getPlannedCount() + ")",
                "Completed only (" + summary.getCompletedCount() + ")");
    }

    public void execute(Path destination, byte[] document) {
        interactor.execute(new ExportTimetablePdfInputData(destination, document));
    }
}
