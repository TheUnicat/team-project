package use_case.export_timetable_pdf;

import java.io.IOException;
import java.nio.file.Path;

public class ExportTimetablePdfInteractor implements ExportTimetablePdfInputBoundary {
    private final ExportTimetablePdfCoursePlanDataAccessInterface coursePlanDataAccess;
    private final TimetablePdfGateway pdfGateway;
    private final ExportTimetablePdfOutputBoundary presenter;

    public ExportTimetablePdfInteractor(
            ExportTimetablePdfCoursePlanDataAccessInterface coursePlanDataAccess,
            TimetablePdfGateway pdfGateway, ExportTimetablePdfOutputBoundary presenter) {
        this.coursePlanDataAccess = coursePlanDataAccess;
        this.pdfGateway = pdfGateway;
        this.presenter = presenter;
    }

    @Override
    public void execute(ExportTimetablePdfInputData inputData) {
        final Path destination;
        try {
            destination = pdfGateway.save(inputData.getDestination(), coursePlanDataAccess.getPlannedCourses());
        }
        catch (IOException | SecurityException exception) {
            presenter.prepareFailView();
            return;
        }

        presenter.prepareSuccessView(new ExportTimetablePdfOutputData(destination));
    }
}
