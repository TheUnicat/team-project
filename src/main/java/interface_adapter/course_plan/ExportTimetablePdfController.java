package interface_adapter.course_plan;

import use_case.export_timetable_pdf.ExportTimetablePdfInputBoundary;
import use_case.export_timetable_pdf.ExportTimetablePdfInputData;

import java.nio.file.Path;

public class ExportTimetablePdfController {
    private final ExportTimetablePdfInputBoundary interactor;

    public ExportTimetablePdfController(ExportTimetablePdfInputBoundary interactor) {
        this.interactor = interactor;
    }

    public void execute(Path destination) {
        interactor.execute(new ExportTimetablePdfInputData(destination));
    }
}
