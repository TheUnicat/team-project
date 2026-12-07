package interface_adapter.course_plan.export_timetable_pdf;

import use_case.export_timetable_pdf.ExportTimetablePdfInputBoundary;
import use_case.export_timetable_pdf.ExportTimetablePdfInputData;

import use_case.export_timetable_pdf.TimetableExportScope;

import java.nio.file.Path;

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

    public void execute(Path destination, byte[] document) {
        interactor.execute(new ExportTimetablePdfInputData(destination, document));
    }
}
