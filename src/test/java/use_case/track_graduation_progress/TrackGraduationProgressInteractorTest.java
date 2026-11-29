package use_case.track_graduation_progress;

import data_access.InMemoryGraduationProgressDataAccessObject;
import data_access.ProgramRequirementsLoader;
import entity.CoursePlan;
import entity.CourseSession;
import entity.PlannedCourse;
import entity.Program;
import entity.ProgramType;
import entity.Requirement;
import org.junit.Test;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.Assert.assertEquals;

public class TrackGraduationProgressInteractorTest {
    private static final String PROGRAM_ID = "ASMAJ1689";
    private static final String COURSE_ID = "CSC207H1";

    @Test
    public void completedCourseIsSatisfied() throws IOException {
        assertEquals(RequirementProgress.Status.SATISFIED,
                evaluate(Set.of(COURSE_ID), new CoursePlan()));
    }

    @Test
    public void plannedCourseIsProjected() throws IOException {
        CoursePlan plan = new CoursePlan();
        plan.addCourse(new PlannedCourse(COURSE_ID, 2, CourseSession.FALL));

        assertEquals(RequirementProgress.Status.EXPECTED,
                evaluate(Set.of(), plan));
    }

    @Test
    public void absentCourseIsOutstanding() throws IOException {
        assertEquals(RequirementProgress.Status.MISSING,
                evaluate(Set.of(), new CoursePlan()));
    }

    private RequirementProgress.Status evaluate(
            Set<String> completedCourseIds, CoursePlan plan) throws IOException {
        Requirement requirement = new ProgramRequirementsLoader()
                .loadSecondYearCourseRequirement(PROGRAM_ID, COURSE_ID);
        Program program = new Program(
                PROGRAM_ID, "Computer Science Major", ProgramType.MAJOR,
                List.of(requirement));

        InMemoryGraduationProgressDataAccessObject dataAccess =
                new InMemoryGraduationProgressDataAccessObject(
                        plan, Map.of(), Map.of(PROGRAM_ID, program), completedCourseIds);

        AtomicReference<TrackGraduationProgressOutputData> output = new AtomicReference<>();
        TrackGraduationProgressInteractor interactor =
                new TrackGraduationProgressInteractor(dataAccess, output::set);

        interactor.execute(new TrackGraduationProgressInputData(
                "TEST-DEGREE", List.of(PROGRAM_ID)));

        RequirementProgress result =
                output.get().getProgramProgress().get(0).getRequirements().get(0);
        assertEquals(COURSE_ID, result.getCourseId());
        return result.getStatus();
    }
}
