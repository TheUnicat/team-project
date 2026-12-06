package use_case.add_course;

import data_access.InMemoryCourseDataAccessObject;
import entity.CourseSession;
import interface_adapter.course_plan.CoursePlanViewModel;
import interface_adapter.course_plan.add_course.AddCoursePresenter;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class AddCourseInteractorTest {
    private final InMemoryCourseDataAccessObject dataAccess = new InMemoryCourseDataAccessObject();
    private final CoursePlanViewModel viewModel = new CoursePlanViewModel();
    private final AddCourseInteractor interactor =
            new AddCourseInteractor(dataAccess, new AddCoursePresenter(viewModel));

    @Test
    public void invalidInputsReportErrorsWithoutAddingCourses() {
        interactor.execute(new AddCourseInputData(" ", 2, CourseSession.FALL));
        assertEquals("Select a course to add.", viewModel.getState().getErrorMessage());

        interactor.execute(new AddCourseInputData("CSC207H1", 6, CourseSession.FALL));
        assertEquals("Select a study year from 1 to 5.", viewModel.getState().getErrorMessage());

        interactor.execute(new AddCourseInputData("CSC207H1", 2, null));
        assertEquals("Select a session for the course.", viewModel.getState().getErrorMessage());
        assertTrue(dataAccess.getPlannedCourses().isEmpty());
    }

    @Test
    public void rejectsDuplicatePlacementButAllowsTheSameCourseInOtherPlacements() {
        interactor.execute(new AddCourseInputData("CSC207H1", 2, CourseSession.FALL));
        interactor.execute(new AddCourseInputData(" csc207h1 ", 2, CourseSession.FALL));

        assertEquals(1, dataAccess.getPlannedCourses().size());
        assertEquals("csc207h1 is already in your plan for Year 2 Fall.", viewModel.getState().getErrorMessage());
        assertTrue(viewModel.getState().getSuccessMessage().isEmpty());

        interactor.execute(new AddCourseInputData("CSC207H1", 2, CourseSession.WINTER));
        interactor.execute(new AddCourseInputData("CSC207H1", 3, CourseSession.FALL));
        assertEquals(3, dataAccess.getPlannedCourses().size());
        assertTrue(viewModel.getState().getErrorMessage().isEmpty());
    }
}
