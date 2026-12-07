package use_case.export_timetable_pdf;

import entity.CourseSession;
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
    public byte[] preparePreview(TimetableExportScope scope, Integer year, CourseSession session) {
        return pdfGateway.render(createTimetableData(scope, year, session));
    }

    @Override
    public TimetablePdfData summarize(Integer year, CourseSession session) {
        return createTimetableData(TimetableExportScope.ALL, year, session);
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

    private TimetablePdfData createTimetableData(TimetableExportScope scope, Integer year, CourseSession session) {
        final List<TimetablePdfData.CourseRow> rows = new ArrayList<>();
        int completedCount = 0;
        for (PlannedCourse course : coursePlanDataAccess.getPlannedCourses()) {
            if ((year != null && course.getStudyYear() != year)
                    || (session != null && course.getSession() != session)) {
                continue;
            }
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
