package use_case.export_timetable_pdf;

import data_access.TimetablePdfDataAccessObject;
import entity.CoursePlan;
import entity.CourseSession;
import entity.CourseStatus;
import entity.PlannedCourse;
import org.junit.Test;

import java.nio.charset.StandardCharsets;

import static org.junit.Assert.assertTrue;

public class ExportTimetablePdfInteractorTest {
    private final CoursePlan coursePlan = new CoursePlan();
    private final RecordingPresenter presenter = new RecordingPresenter();
    private final ExportTimetablePdfInputBoundary interactor = new ExportTimetablePdfInteractor(
            coursePlan::getPlannedCourses, new TimetablePdfDataAccessObject(), presenter);

    @Test
    public void previewIncludesCourseDetailsAndBothStatuses() {
        coursePlan.addCourse(new PlannedCourse("CSC207H1", 2, CourseSession.FALL));
        coursePlan.addCourse(new PlannedCourse("MAT237Y1", 3, CourseSession.WINTER));
        assertTrue(coursePlan.updateCourseStatus(0, CourseStatus.COMPLETED));

        final String pdf = previewText();

        assertTrue(pdf.startsWith("%PDF-"));
        assertTrue(pdf.contains("1 planned") && pdf.contains("1 completed"));
        assertRowAppearsInOrder(pdf, "CSC207H1", "Year 2", "Fall", "Completed");
        assertRowAppearsInOrder(pdf, "MAT237Y1", "Year 3", "Winter", "Planned");
    }

    @Test
    public void previewIncludesEmptyStateAndPageNumber() {
        final String pdf = previewText();

        assertTrue(pdf.contains("No courses planned."));
        assertTrue(pdf.contains("Page 1 of 1"));
    }

    @Test
    public void previewPaginatesLongTimetables() {
        for (int index = 1; index <= 22; index++) {
            coursePlan.addCourse(new PlannedCourse("CSC" + (200 + index), 2, CourseSession.FALL));
        }

        final String pdf = previewText();

        assertTrue(pdf.contains("Page 1 of 2"));
        assertTrue(pdf.contains("Page 2 of 2"));
        assertTrue(pdf.indexOf("(CSC222)") > pdf.indexOf("(Page 1 of 2)"));
    }

    private String previewText() {
        return new String(interactor.preparePreview(), StandardCharsets.ISO_8859_1);
    }

    private static void assertRowAppearsInOrder(String pdf, String... cells) {
        int previous = -1;
        for (String cell : cells) {
            final int position = pdf.indexOf("(" + cell + ")", previous + 1);
            assertTrue("Missing PDF cell " + cell, position > previous);
            previous = position;
        }
    }

    private static final class RecordingPresenter implements ExportTimetablePdfOutputBoundary {
        @Override
        public void prepareSuccessView(ExportTimetablePdfOutputData outputData) {
        }

        @Override
        public void prepareFailView() {
        }
    }
}
