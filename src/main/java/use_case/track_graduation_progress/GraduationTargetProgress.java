package use_case.track_graduation_progress;

import entity.LaterYearRequirements;

import java.util.List;
import java.util.Optional;

/**
 * The graduation progress for one selected degree or program.
 */
public class GraduationTargetProgress {
    private final String targetId;
    private final boolean requirementsAvailable;
    private final List<RequirementProgress> requirements;
    private final List<RequirementProgress> firstYearRequirements;
    private final Optional<LaterYearsProgress> laterYearsProgress;
    private final Optional<LaterYearRequirements> laterYearRequirements;

    public GraduationTargetProgress(
            String targetId,
            boolean requirementsAvailable,
            List<RequirementProgress> requirements) {
        this(targetId, requirementsAvailable, requirements, List.of(), Optional.empty(), Optional.empty());
    }

    public GraduationTargetProgress(
            String targetId,
            boolean requirementsAvailable,
            List<RequirementProgress> requirements,
            List<RequirementProgress> firstYearRequirements,
            Optional<LaterYearsProgress> laterYearsProgress,
            Optional<LaterYearRequirements> laterYearRequirements) {
        this.targetId = targetId;
        this.requirementsAvailable = requirementsAvailable;
        this.requirements = List.copyOf(requirements);
        this.firstYearRequirements = List.copyOf(firstYearRequirements);
        this.laterYearsProgress = laterYearsProgress;
        this.laterYearRequirements = laterYearRequirements;
    }

    public String getTargetId() {
        return targetId;
    }

    public boolean areRequirementsAvailable() {
        return requirementsAvailable;
    }

    public List<RequirementProgress> getRequirements() {
        return requirements;
    }

    public Optional<RequirementProgress.Status> getLaterYearsStatus() {
        return laterYearsProgress.map(LaterYearsProgress::getStatus);
    }

    public Optional<LaterYearsProgress> getLaterYearsProgress() {
        return laterYearsProgress;
    }

    public List<RequirementProgress> getFirstYearRequirements() {
        return firstYearRequirements;
    }

    public Optional<LaterYearRequirements> getLaterYearRequirements() {
        return laterYearRequirements;
    }

    public static final class LaterYearsProgress {
        private final RequirementProgress.Status status;
        private final double countableCredits;
        private final boolean includesPlannedCredits;

        LaterYearsProgress(RequirementProgress.Status status, double countableCredits,
                           boolean includesPlannedCredits) {
            this.status = status;
            this.countableCredits = countableCredits;
            this.includesPlannedCredits = includesPlannedCredits;
        }

        public RequirementProgress.Status getStatus() {
            return status;
        }

        public double getCountableCredits() {
            return countableCredits;
        }

        public boolean includesPlannedCredits() {
            return includesPlannedCredits;
        }
    }
}
