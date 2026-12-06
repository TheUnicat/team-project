package use_case.track_graduation_progress;

import data_access.InMemoryGraduationProgressDataAccessObject;
import data_access.ProgramRequirementsLoader;
import entity.Course;
import entity.CoursePlan;
import entity.CourseSession;
import entity.PlannedCourse;
import entity.Program;
import entity.ProgramType;
import entity.CourseCompletionRequirement;
import interface_adapter.track_graduation_progress.TrackGraduationProgressPresenter;
import interface_adapter.track_graduation_progress.TrackGraduationProgressViewModel;
import org.junit.Test;

import java.io.IOException;
import java.util.List;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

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

    @Test
    public void coursesFromDifferentFirstYearPathwaysAreOutstanding() throws IOException {
        assertEquals(RequirementProgress.Status.MISSING,
                evaluateFirstYearCs(Set.of("CSC108H1", "CSC111H1"), new CoursePlan()));
    }

    @Test
    public void firstYearPathwayWithPlannedCourseIsProjected() throws IOException {
        CoursePlan plan = new CoursePlan();
        plan.addCourse(new PlannedCourse("CSC165H1", 3, CourseSession.FALL));

        assertEquals(RequirementProgress.Status.EXPECTED,
                evaluateFirstYearCs(Set.of("CSC108H1", "CSC148H1"), plan));
    }

    @Test
    public void completedAlternativeFirstYearPathwayIsSatisfied() throws IOException {
        assertEquals(RequirementProgress.Status.SATISFIED,
                evaluateFirstYearCs(Set.of("CSC110Y1", "CSC111H1"), new CoursePlan()));
    }

    @Test
    public void evaluatesLaterYearsFromCompletedAndPlannedCourseDetails() throws IOException {
        Map<String, Course> catalog = new HashMap<>();
        for (Course course : List.of(
                new Course("CSC301H1", 3, false, 0.5), new Course("CSC412H1", 4, false, 0.5),
                new Course("CSC311H1", 3, false, 0.5), new Course("CSC309H1", 3, false, 0.5),
                new Course("MAT235H1", 2, false, 0.5), new Course("MAT236H1", 2, false, 0.5))) {
            catalog.put(course.getCourseId(), course);
        }
        Set<String> incomplete = new HashSet<>(catalog.keySet());
        incomplete.remove("MAT236H1");
        CoursePlan plan = new CoursePlan();
        plan.addCourse(new PlannedCourse("MAT236H1", 1, CourseSession.FALL));

        assertEquals(RequirementProgress.Status.SATISFIED,
                evaluateLaterYears(catalog.keySet(), new CoursePlan(), catalog));
        assertEquals(RequirementProgress.Status.EXPECTED,
                evaluateLaterYears(incomplete, plan, catalog));
        assertEquals(RequirementProgress.Status.MISSING,
                evaluateLaterYears(incomplete, new CoursePlan(), catalog));

        catalog.remove("MAT236H1");
        assertEquals(RequirementProgress.Status.NEEDS_REVIEW,
                evaluateLaterYears(incomplete, plan, catalog));
    }

    @Test
    public void presentsFirstSecondAndLaterYearSections() throws IOException {
        ProgramRequirementsLoader loader = new ProgramRequirementsLoader();
        Program program = new Program(PROGRAM_ID, "Computer Science Major", ProgramType.MAJOR,
                loader.loadFirstYearRequirements(PROGRAM_ID),
                loader.loadSecondYearRequirements(PROGRAM_ID),
                loader.loadLaterYearRequirements(PROGRAM_ID));
        InMemoryGraduationProgressDataAccessObject dataAccess =
                new InMemoryGraduationProgressDataAccessObject(
                        new CoursePlan(), Map.of(), Map.of(PROGRAM_ID, program), Set.of());
        TrackGraduationProgressViewModel viewModel = new TrackGraduationProgressViewModel();
        new TrackGraduationProgressInteractor(
                dataAccess, new TrackGraduationProgressPresenter(viewModel, PROGRAM_ID))
                .execute(new TrackGraduationProgressInputData("TEST-DEGREE", List.of(PROGRAM_ID)));

        List<String> rows = viewModel.getRequirementRows();
        assertEquals("First Year", rows.get(0));
        assertTrue(rows.get(1).contains("(CSC110Y1 and CSC111H1)"));
        assertEquals("Second Year", rows.get(4));
        assertEquals("CSC207H1 — Outstanding", rows.get(5));
        assertEquals("Later Years", rows.get(11));
        assertEquals("Credits — 0/3.0", rows.get(12));
        assertEquals("Select 3.0 credits from groups A, B, C.", rows.get(13));
        assertTrue(rows.containsAll(List.of("Group A", "Group B", "Group C", "Credit limits")));
        assertTrue(rows.contains("• Listed courses: CSC209H1"));
        assertTrue(rows.contains("• 300/400-level CSC courses"));
        assertTrue(rows.contains("• Excludes courses in Group B"));
        assertTrue(rows.stream().anyMatch(row -> row.startsWith("• Listed courses:")
                && row.contains("CSC490H1")));
        assertTrue(rows.stream().anyMatch(row -> row.startsWith("• Course options:")
                && row.contains("(MAT235H1 and MAT236H1)")));
        assertTrue(rows.contains("• at least 0.5 credits from groups A/B, CSC, 400-level."));
        assertTrue(rows.stream().anyMatch(row -> row.startsWith("• Integrative activity:")
                && row.contains("CSC301H1")));
    }

    private RequirementProgress.Status evaluateLaterYears(
            Set<String> completed, CoursePlan plan, Map<String, Course> catalog) throws IOException {
        Program program = new Program(PROGRAM_ID, "Computer Science Major", ProgramType.MAJOR,
                List.of(), new ProgramRequirementsLoader().loadLaterYearRequirements(PROGRAM_ID));
        InMemoryGraduationProgressDataAccessObject dataAccess =
                new InMemoryGraduationProgressDataAccessObject(
                        plan, Map.of(), Map.of(PROGRAM_ID, program), completed,
                        courseId -> Optional.ofNullable(catalog.get(courseId)));
        AtomicReference<TrackGraduationProgressOutputData> output = new AtomicReference<>();
        new TrackGraduationProgressInteractor(dataAccess, output::set)
                .execute(new TrackGraduationProgressInputData("TEST-DEGREE", List.of(PROGRAM_ID)));
        return output.get().getProgramProgress().get(0).getLaterYearsStatus().orElseThrow();
    }

    private RequirementProgress.Status evaluateFirstYearCs(
            Set<String> completedCourseIds, CoursePlan plan) throws IOException {
        List<CourseCompletionRequirement> firstYearRequirements = new ProgramRequirementsLoader()
                .loadFirstYearRequirements(PROGRAM_ID);
        Program program = new Program(
                PROGRAM_ID, "Computer Science Major", ProgramType.MAJOR,
                firstYearRequirements);

        InMemoryGraduationProgressDataAccessObject dataAccess =
                new InMemoryGraduationProgressDataAccessObject(
                        plan, Map.of(), Map.of(PROGRAM_ID, program), completedCourseIds);

        AtomicReference<TrackGraduationProgressOutputData> output = new AtomicReference<>();
        TrackGraduationProgressInteractor interactor =
                new TrackGraduationProgressInteractor(dataAccess, output::set);
        interactor.execute(new TrackGraduationProgressInputData(
                "TEST-DEGREE", List.of(PROGRAM_ID)));

        // The First Year loader returns the CS requirement before mathematics.
        RequirementProgress csProgress = output.get()
                .getProgramProgress().get(0).getRequirements().get(0);
        return csProgress.getStatus();
    }

    private RequirementProgress.Status evaluate(
            Set<String> completedCourseIds, CoursePlan plan) throws IOException {
        CourseCompletionRequirement requirement = new ProgramRequirementsLoader()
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
        assertEquals(COURSE_ID, result.getRequirement().getCourseId());
        return result.getStatus();
    }
}
