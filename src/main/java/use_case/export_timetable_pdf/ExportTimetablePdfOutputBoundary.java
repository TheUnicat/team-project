package use_case.export_timetable_pdf;

public interface ExportTimetablePdfOutputBoundary {
    void prepareSuccessView(ExportTimetablePdfOutputData outputData);

    void prepareFailView();
}
