package data_access;

import entity.CoursePlan;
import entity.CourseStatus;
import entity.PlannedCourse;
import entity.Degree;
import entity.Program;
import use_case.track_graduation_progress.TrackGraduationProgressDataAccessInterface;

import java.util.Map;
import java.util.Optional;
import java.util.HashSet;
import java.util.Set;

/**
 * Reads course statuses for graduation progress from the shared course plan.
 */
public class InMemoryGraduationProgressDataAccessObject
        implements TrackGraduationProgressDataAccessInterface{
    private final CoursePlan coursePlan;
    private final Map<String, Degree> degreesById;
    private final Map<String, Program> programsById;
    private final Set<String> completedCourseIds;

    public InMemoryGraduationProgressDataAccessObject(
            CoursePlan coursePlan,
            Map<String, Degree> degreesById,
            Map<String, Program> programsById,
            Set<String> completedCourseIds) {
        this.coursePlan = coursePlan;
        this.degreesById = Map.copyOf(degreesById);
        this.programsById = Map.copyOf(programsById);
        this.completedCourseIds = Set.copyOf(completedCourseIds);
    }
    /**
     * Collects only the course IDs still marked planned.
     *
     * @return a new set of unique planned course IDs, empty if the plan is empty
     */
    @Override
    public Set<String> getPlannedCourseIds() {
        return getCourseIdsWithStatus(CourseStatus.PLANNED);
    }

    @Override
    public Optional<Degree> findDegreeById(String degreeId) {
        return Optional.ofNullable(degreesById.get(degreeId));
    }

    @Override
    public Optional<Program> findProgramById(String programId) {
        return Optional.ofNullable(programsById.get(programId));
    }

    @Override
    public Set<String> getCompletedCourseIds() {
        Set<String> courseIds = getCourseIdsWithStatus(CourseStatus.COMPLETED);
        courseIds.addAll(completedCourseIds);
        return courseIds;
    }

    private Set<String> getCourseIdsWithStatus(CourseStatus status) {
        Set<String> courseIds = new HashSet<>();
        for (PlannedCourse course : coursePlan.getPlannedCourses()) {
            if (course.getStatus() == status) {
                courseIds.add(course.getCourseId());
            }
        }
        return courseIds;
    }
}
