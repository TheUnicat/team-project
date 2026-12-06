package use_case.track_graduation_progress;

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

    private final CourseRuleOutput requirement;
    private final Status status;

    public RequirementProgress(CourseRuleOutput requirement, Status status) {
        this.requirement = requirement;
        this.status = status;
    }

    public CourseRuleOutput getRequirement() {
        return requirement;
    }

    public Status getStatus() {
        return status;
    }
}
