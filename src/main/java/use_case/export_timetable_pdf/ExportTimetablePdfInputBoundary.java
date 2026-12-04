package use_case.export_timetable_pdf;

public interface ExportTimetablePdfInputBoundary {
    byte[] preparePreview();

    void execute(ExportTimetablePdfInputData inputData);
}
