package use_case.export_timetable_pdf;

import entity.CourseStatus;
import entity.PlannedCourse;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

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
    public byte[] preparePreview(TimetableExportScope scope) {
        return pdfGateway.render(createTimetableData(scope));
    }

    @Override
    public void execute(ExportTimetablePdfInputData inputData) {
        final Path destination;
        try {
            destination = pdfGateway.save(inputData.getDestination(), inputData.getDocument());
        }
        catch (IOException | SecurityException exception) {
            presenter.prepareFailView();
            return;
        }

        presenter.prepareSuccessView(new ExportTimetablePdfOutputData(destination));
    }

    private TimetablePdfData createTimetableData(TimetableExportScope scope) {
        final List<TimetablePdfData.CourseRow> rows = new ArrayList<>();
        int completedCount = 0;
        for (PlannedCourse course : coursePlanDataAccess.getPlannedCourses()) {
            final boolean completed = course.getStatus() == CourseStatus.COMPLETED;
            if ((scope == TimetableExportScope.PLANNED_ONLY && completed)
                    || (scope == TimetableExportScope.COMPLETED_ONLY && !completed)) {
                continue;
            }
            if (completed) {
                completedCount++;
            }
            rows.add(new TimetablePdfData.CourseRow(
                    course.getCourseId(), course.getStudyYear(), course.getSession().toString(), completed));
        }
        return new TimetablePdfData(rows, completedCount);
    }
}
