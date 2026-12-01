package use_case.track_graduation_progress;

import java.util.List;

/**
 * The evaluation result for one requirement, which may have several course options.
 */
public class RequirementProgress {
    public enum Status {
        SATISFIED,
        EXPECTED,
        MISSING
    }

    private final List<String> courseOptions;
    private final Status status;

    public RequirementProgress(String courseId, Status status) {
        this(List.of(courseId), status);
    }

    public RequirementProgress(List<String> courseOptions, Status status) {
        this.courseOptions = List.copyOf(courseOptions);
        this.status = status;
    }

    public List<String> getCourseOptions() {
        return courseOptions;
    }

    public String getCourseId() {
        if (courseOptions.size() != 1) {
            throw new IllegalStateException("This result does not represent a single course");
        }
        return courseOptions.get(0);
    }

    public Status getStatus() {
        return status;
    }
}