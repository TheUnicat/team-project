package use_case.track_graduation_progress;

import entity.CourseCompletionRequirement;

import java.util.List;

/**
 * The evaluation result for one requirement.
 */
public class RequirementProgress {
    public enum Status {
        SATISFIED,
        EXPECTED,
        MISSING,
        NEEDS_REVIEW
    }

    private final CourseCompletionRequirement requirement;
    private final Status status;

    public RequirementProgress(CourseCompletionRequirement requirement, Status status) {
        this.requirement = requirement;
        this.status = status;
    }

    public CourseCompletionRequirement getRequirement() {
        return requirement;
    }

    public List<String> getCourseOptions() {
        return requirement.getCourseOptions();
    }

    public String getCourseId() {
        return requirement.getCourseId();
    }

    public Status getStatus() {
        return status;
    }
}
