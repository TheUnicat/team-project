package use_case.track_graduation_progress;

import entity.Course;
import entity.Degree;
import entity.Program;

import java.util.Optional;
import java.util.Set;

/**
 * Provides the data needed to evaluate graduation progress.
 */
public interface TrackGraduationProgressDataAccessInterface {
    Optional<Degree> findDegreeById(String degreeId);

    Optional<Program> findProgramById(String programId);

    Set<String> getCompletedCourseIds();

    Set<String> getPlannedCourseIds();

    /**
     * Looks up catalog details for a course used in a credit requirement.
     *
     * @param courseId the full course ID, such as CSC490H1
     * @return the course details if available
     */
    default Optional<Course> findCourseById(String courseId) {
        return Optional.empty();
    }
}
