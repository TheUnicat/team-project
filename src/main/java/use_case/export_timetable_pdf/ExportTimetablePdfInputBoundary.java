package use_case.export_timetable_pdf;

public interface ExportTimetablePdfInputBoundary {
    default byte[] preparePreview() {
        return preparePreview(TimetableExportScope.ALL);
    }

    byte[] preparePreview(TimetableExportScope scope);

    void execute(ExportTimetablePdfInputData inputData);
}
