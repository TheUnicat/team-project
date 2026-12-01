package use_case.update_course_status;

import data_access.InMemoryCourseDataAccessObject;
import data_access.InMemoryGraduationProgressDataAccessObject;
import entity.CourseCompletionRequirement;
import entity.CourseSession;
import entity.CourseStatus;
import entity.Program;
import entity.ProgramType;
import interface_adapter.course_plan.CoursePlanViewModel;
import interface_adapter.course_plan.add_course.AddCoursePresenter;
import interface_adapter.course_plan.update_course_status.UpdateCourseStatusPresenter;
import org.junit.Test;
import use_case.add_course.AddCourseInputData;
import use_case.add_course.AddCourseInteractor;
import use_case.track_graduation_progress.RequirementProgress.Status;
import use_case.track_graduation_progress.TrackGraduationProgressInputData;
import use_case.track_graduation_progress.TrackGraduationProgressInteractor;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

public class UpdateCourseStatusInteractorTest {
    private static final String COURSE_ID = "CSC207H1";
    private static final String PROGRAM_ID = "ASMAJ1689";

    @Test
    public void switchingOneEntryUpdatesThePlanDisplayAndGraduationProgress() {
        final InMemoryCourseDataAccessObject dao = new InMemoryCourseDataAccessObject();
        final CoursePlanViewModel viewModel = new CoursePlanViewModel();
        final AddCourseInteractor addCourse = new AddCourseInteractor(dao, new AddCoursePresenter(viewModel));
        final UpdateCourseStatusInteractor update =
                new UpdateCourseStatusInteractor(dao, new UpdateCourseStatusPresenter(viewModel));

        final Program program = new Program(PROGRAM_ID, "Computer Science", ProgramType.MAJOR,
                List.of(new CourseCompletionRequirement(COURSE_ID)));
        final InMemoryGraduationProgressDataAccessObject trackerDao =
                new InMemoryGraduationProgressDataAccessObject(
                        dao.getCoursePlan(), Map.of(), Map.of(PROGRAM_ID, program), Set.of());
        final List<Status> progress = new ArrayList<>();
        final TrackGraduationProgressInteractor tracker = new TrackGraduationProgressInteractor(trackerDao,
                output -> progress.add(output.getProgramProgress().get(0).getRequirements().get(0).getStatus()));
        final TrackGraduationProgressInputData progressRequest =
                new TrackGraduationProgressInputData("HBSC", List.of(PROGRAM_ID));

        addCourse.execute(new AddCourseInputData(COURSE_ID, 2, CourseSession.FALL));
        addCourse.execute(new AddCourseInputData(COURSE_ID, 2, CourseSession.WINTER));
        assertEquals("CSC207H1 | Year 2 | Fall | Planned", viewModel.getState().getPlannedCourses().get(0).toString());
        tracker.execute(progressRequest);

        update.execute(new UpdateCourseStatusInputData(0, CourseStatus.COMPLETED));
        assertEquals(Set.of(COURSE_ID), trackerDao.getPlannedCourseIds());
        assertEquals(Set.of(COURSE_ID), trackerDao.getCompletedCourseIds());
        assertEquals("CSC207H1 | Year 2 | Fall | Completed", viewModel.getState().getPlannedCourses().get(0).toString());
        assertEquals(CourseStatus.PLANNED, dao.getCoursePlan().getPlannedCourses().get(1).getStatus());
        assertEquals("CSC207H1 | Year 2 | Winter | Planned", viewModel.getState().getPlannedCourses().get(1).toString());
        tracker.execute(progressRequest);

        update.execute(new UpdateCourseStatusInputData(0, CourseStatus.PLANNED));
        assertEquals(Set.of(), trackerDao.getCompletedCourseIds());
        assertEquals(CourseStatus.PLANNED, viewModel.getState().getPlannedCourses().get(0).getStatus());
        tracker.execute(progressRequest);
        assertEquals(List.of(Status.EXPECTED, Status.SATISFIED, Status.EXPECTED), progress);

        update.execute(new UpdateCourseStatusInputData(-1, CourseStatus.COMPLETED));
        assertFalse(viewModel.getState().getErrorMessage().isEmpty());
        assertEquals(CourseStatus.PLANNED, dao.getCoursePlan().getPlannedCourses().get(0).getStatus());
    }
}
