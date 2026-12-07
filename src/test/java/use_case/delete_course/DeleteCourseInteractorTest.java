package use_case.delete_course;

import entity.CoursePlan;
import entity.CourseSession;
import entity.PlannedCourse;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

public class DeleteCourseInteractorTest {
    private final CoursePlan coursePlan = new CoursePlan();
    private final RecordingPresenter presenter = new RecordingPresenter();
    private final DeleteCourseInputBoundary interactor =
            new DeleteCourseInteractor(coursePlan::removeCourseAt, presenter);

    @Test
    public void deletesOnlySelectedEntryWhenCourseIdsMatch() {
        final PlannedCourse fall = new PlannedCourse("CSC207H1", 2, CourseSession.FALL);
        final PlannedCourse winter = new PlannedCourse("CSC207H1", 2, CourseSession.WINTER);
        coursePlan.addCourse(fall);
        coursePlan.addCourse(winter);

        interactor.execute(new DeleteCourseInputData(1));

        assertEquals(List.of(fall), coursePlan.getPlannedCourses());
        assertEquals(1, presenter.result.getCourseIndex());
        assertEquals("CSC207H1", presenter.result.getCourseId());
        assertNull(presenter.errorMessage);
    }

    @Test
    public void reportsFailureWhenNoCourseIsSelected() {
        final PlannedCourse course = new PlannedCourse("CSC207H1", 2, CourseSession.FALL);
        coursePlan.addCourse(course);

        interactor.execute(new DeleteCourseInputData(-1));

        assertEquals(List.of(course), coursePlan.getPlannedCourses());
        assertEquals("Select a planned course to delete.", presenter.errorMessage);
        assertNull(presenter.result);
    }

    @Test
    public void reportsFailureWhenIndexIsPastEndOfPlan() {
        final PlannedCourse course = new PlannedCourse("CSC207H1", 2, CourseSession.FALL);
        coursePlan.addCourse(course);

        interactor.execute(new DeleteCourseInputData(1));

        assertEquals(List.of(course), coursePlan.getPlannedCourses());
        assertEquals("Select a planned course to delete.", presenter.errorMessage);
        assertNull(presenter.result);
    }

    private static final class RecordingPresenter implements DeleteCourseOutputBoundary {
        private DeleteCourseOutputData result;
        private String errorMessage;

        @Override
        public void prepareSuccessView(DeleteCourseOutputData outputData) {
            result = outputData;
        }

        @Override
        public void prepareFailView(String message) {
            errorMessage = message;
        }
    }
}
