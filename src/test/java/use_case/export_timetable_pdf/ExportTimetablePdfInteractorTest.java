package use_case.export_timetable_pdf;

import data_access.TimetablePdfDataAccessObject;
import entity.CoursePlan;
import entity.CourseSession;
import entity.CourseStatus;
import entity.PlannedCourse;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public class ExportTimetablePdfInteractorTest {
    @Rule
    public final TemporaryFolder temporaryFolder = new TemporaryFolder();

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

    @Test
    public void exportSavesExactPreviewEvenWhenPlanChanges() throws IOException {
        coursePlan.addCourse(new PlannedCourse("CSC207H1", 2, CourseSession.FALL));
        final Path destination = temporaryFolder.getRoot().toPath().resolve("timetable.pdf");
        final byte[] preview = interactor.preparePreview();
        assertFalse(Files.exists(destination));
        assertTrue(coursePlan.updateCourseStatus(0, CourseStatus.COMPLETED));

        interactor.execute(new ExportTimetablePdfInputData(destination, preview));

        assertArrayEquals(preview, Files.readAllBytes(destination));
        assertEquals(destination.toAbsolutePath(), presenter.savedPath);
        assertFalse(presenter.failed);
    }

    @Test
    public void exportReportsFailureWhenDestinationDirectoryIsMissing() {
        final Path destination = temporaryFolder.getRoot().toPath().resolve("missing/timetable.pdf");

        interactor.execute(new ExportTimetablePdfInputData(destination, interactor.preparePreview()));

        assertTrue(presenter.failed);
        assertNull(presenter.savedPath);
        assertFalse(Files.exists(destination));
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
        private Path savedPath;
        private boolean failed;

        @Override
        public void prepareSuccessView(ExportTimetablePdfOutputData outputData) {
            savedPath = outputData.getSavedPath();
        }

        @Override
        public void prepareFailView() {
            failed = true;
        }
    }
}
