package use_case.export_timetable_pdf;

import data_access.TimetablePdfDataAccessObject;
import entity.CoursePlan;
import entity.CourseSession;
import entity.CourseStatus;
import entity.PlannedCourse;
import interface_adapter.course_plan.export_timetable_pdf.ExportTimetablePdfController;
import org.junit.Test;

import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

public class TimetableExportScopeTest {
    @Test
    public void previewOptionsFilterCoursesAndRecalculateTotals() {
        final CoursePlan plan = new CoursePlan();
        plan.addCourse(new PlannedCourse("CSC207H1", 2, CourseSession.FALL));
        plan.addCourse(new PlannedCourse("MAT237Y1", 2, CourseSession.FALL));
        assertTrue(plan.updateCourseStatus(1, CourseStatus.COMPLETED));

        final ExportTimetablePdfController controller = createController(plan);
        final String all = pdfText(controller.preparePreview());
        final String planned = pdfText(controller.preparePlannedPreview());
        final String completed = pdfText(controller.prepareCompletedPreview());

        assertTrue(all.contains("(CSC207H1)") && all.contains("(MAT237Y1)"));
        assertTrue(all.contains("2 total   /   1 planned   /   1 completed"));
        assertTrue(planned.contains("(CSC207H1)"));
        assertFalse(planned.contains("(MAT237Y1)"));
        assertTrue(planned.contains("1 total   /   1 planned   /   0 completed"));
        assertTrue(completed.contains("(MAT237Y1)"));
        assertFalse(completed.contains("(CSC207H1)"));
        assertTrue(completed.contains("1 total   /   0 planned   /   1 completed"));
    }

    @Test
    public void completedPreviewSupportsNoMatchingCourses() {
        final CoursePlan plan = new CoursePlan();
        plan.addCourse(new PlannedCourse("CSC207H1", 2, CourseSession.FALL));

        final String completed = pdfText(createController(plan).prepareCompletedPreview());

        assertFalse(completed.contains("(CSC207H1)"));
        assertTrue(completed.contains("0 total   /   0 planned   /   0 completed"));
        assertTrue(completed.contains("Page 1 of 1"));
    }

    @Test
    public void countsAndPreviewUseTheSelectedYearAndSession() {
        final CoursePlan plan = new CoursePlan();
        plan.addCourse(new PlannedCourse("CSC207H1", 2, CourseSession.FALL));
        plan.addCourse(new PlannedCourse("CSC236H1", 2, CourseSession.FALL));
        plan.addCourse(new PlannedCourse("MAT237Y1", 3, CourseSession.FALL));
        plan.addCourse(new PlannedCourse("CSC209H1", 2, CourseSession.WINTER));
        assertTrue(plan.updateCourseStatus(1, CourseStatus.COMPLETED));
        final ExportTimetablePdfController controller = createController(plan);

        assertEquals(List.of("All courses (2)", "Planned only (1)", "Completed only (1)"),
                controller.scopeLabels(2, CourseSession.FALL));
        assertEquals(List.of("All courses (1)", "Planned only (1)", "Completed only (0)"),
                controller.scopeLabels(2, CourseSession.WINTER));
        assertEquals(List.of("All courses (0)", "Planned only (0)", "Completed only (0)"),
                controller.scopeLabels(3, CourseSession.WINTER));

        final String completed = pdfText(controller.preparePreview(2, CourseSession.FALL, CourseStatus.COMPLETED));

        assertTrue(completed.contains("(CSC236H1)"));
        assertFalse(completed.contains("(CSC207H1)"));
        assertFalse(completed.contains("(MAT237Y1)"));
        assertFalse(completed.contains("(CSC209H1)"));
        assertTrue(completed.contains("1 total   /   0 planned   /   1 completed"));
    }

    private static ExportTimetablePdfController createController(CoursePlan plan) {
        final ExportTimetablePdfOutputBoundary presenter = new ExportTimetablePdfOutputBoundary() {
            @Override
            public void prepareSuccessView(ExportTimetablePdfOutputData outputData) {
                fail("A preview must not report a save.");
            }

            @Override
            public void prepareFailView() {
                fail("Preparing a preview must not call the save failure callback.");
            }
        };
        return new ExportTimetablePdfController(new ExportTimetablePdfInteractor(
                plan::getPlannedCourses, new TimetablePdfDataAccessObject(), presenter));
    }

    private static String pdfText(byte[] document) {
        return new String(document, StandardCharsets.ISO_8859_1);
    }
}
