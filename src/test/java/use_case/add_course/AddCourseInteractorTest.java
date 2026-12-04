package use_case.add_course;

import data_access.InMemoryCourseDataAccessObject;
import entity.CourseSession;
import entity.CourseStatus;
import org.junit.Before;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public class AddCourseInteractorTest {
    private InMemoryCourseDataAccessObject dao;
    private RecordingPresenter presenter;
    private AddCourseInteractor interactor;

    /** Remembers the last result the interactor sent. */
    private static class RecordingPresenter implements AddCourseOutputBoundary {
        AddCourseOutputData success;
        String error;

        @Override
        public void prepareSuccessView(AddCourseOutputData outputData) {
            success = outputData;
            error = null;
        }

        @Override
        public void prepareFailView(String errorMessage) {
            success = null;
            error = errorMessage;
        }

        @Override
        public void preparePlanLoadedView(List<AddCourseOutputData> courses) {
        }
    }

    @Before
    public void setUp() {
        dao = new InMemoryCourseDataAccessObject();
        presenter = new RecordingPresenter();
        interactor = new AddCourseInteractor(dao, presenter);
    }

    private void add(String courseId, int year, CourseSession session) {
        interactor.execute(new AddCourseInputData(courseId, year, session));
    }

    @Test
    public void addsHalfYearCourseToSingleTerm() {
        add("CSC148H1", 1, CourseSession.WINTER);

        assertNull(presenter.error);
        assertEquals("CSC148H1", presenter.success.getCourseId());
        assertEquals(1, presenter.success.getStudyYear());
        assertEquals(CourseSession.WINTER, presenter.success.getSession());
        assertEquals(CourseStatus.PLANNED, presenter.success.getStatus());
        assertEquals(1, dao.getPlannedCourses().size());
    }

    @Test
    public void normalisesCourseCode() {
        add("  csc148h1 ", 1, CourseSession.FALL);

        assertEquals("CSC148H1", dao.getPlannedCourses().get(0).getCourseId());
    }

    @Test
    public void rejectsMissingCourse() {
        add("  ", 1, CourseSession.FALL);

        assertEquals("Search for a course before adding it.", presenter.error);
        assertTrue(dao.getPlannedCourses().isEmpty());
    }

    @Test
    public void rejectsMissingSession() {
        add("CSC148H1", 1, null);

        assertEquals("Choose a session for CSC148H1.", presenter.error);
        assertTrue(dao.getPlannedCourses().isEmpty());
    }

    @Test
    public void rejectsSameCourseInSameYearAndSession() {
        add("CSC207H1", 2, CourseSession.FALL);
        add("CSC207H1", 2, CourseSession.FALL);

        assertEquals("CSC207H1 is already planned for Year 2, Fall.", presenter.error);
        assertEquals(1, dao.getPlannedCourses().size());
    }

    @Test
    public void allowsSameCourseInAnotherTermForRetake() {
        add("CSC207H1", 2, CourseSession.FALL);
        add("CSC207H1", 2, CourseSession.WINTER);

        assertNull(presenter.error);
        assertEquals(2, dao.getPlannedCourses().size());
    }

    @Test
    public void rejectsFullYearCourseInSingleTerm() {
        add("MAT133Y1", 1, CourseSession.FALL);

        assertEquals("MAT133Y1 is a full-year course. Choose Fall-Winter or Summer - Full.", presenter.error);
        assertTrue(dao.getPlannedCourses().isEmpty());
    }

    @Test
    public void addsFullYearCourseToFullLengthSession() {
        add("MAT133Y1", 1, CourseSession.FALL_WINTER);
        add("CSC110Y1", 1, CourseSession.SUMMER_FULL);

        assertNull(presenter.error);
        assertEquals(2, dao.getPlannedCourses().size());
    }

    @Test
    public void rejectsHalfYearCourseInFullLengthSession() {
        add("CSC148H1", 1, CourseSession.FALL_WINTER);

        assertEquals("CSC148H1 is a half-year course. Choose a single term, not Fall-Winter.", presenter.error);
        assertTrue(dao.getPlannedCourses().isEmpty());
    }

    @Test
    public void skipsLengthCheckForCodesWithoutLengthLetter() {
        add("CSC207", 2, CourseSession.FALL_WINTER);

        assertNull(presenter.error);
        assertEquals(1, dao.getPlannedCourses().size());
    }
}
