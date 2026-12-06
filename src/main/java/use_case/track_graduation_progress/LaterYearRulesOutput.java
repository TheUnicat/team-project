package use_case.track_graduation_progress;

import java.util.List;
import java.util.Set;

/** Catalog values needed to display Later Years rules. */
public final class LaterYearRulesOutput {
    private final double requiredCredits;
    private final List<Group> groups;
    private final List<CreditLimit> creditConstraints;
    private final Set<String> integrativeCourseIds;

    LaterYearRulesOutput(
            double requiredCredits,
            List<Group> groups,
            List<CreditLimit> creditConstraints,
            Set<String> integrativeCourseIds) {
        this.requiredCredits = requiredCredits;
        this.groups = List.copyOf(groups);
        this.creditConstraints = List.copyOf(creditConstraints);
        this.integrativeCourseIds = Set.copyOf(integrativeCourseIds);
    }

    public double getRequiredCredits() {
        return requiredCredits;
    }

    public List<Group> getGroups() {
        return groups;
    }

    public List<CreditLimit> getCreditConstraints() {
        return creditConstraints;
    }

    public Set<String> getIntegrativeCourseIds() {
        return integrativeCourseIds;
    }

    public static final class Group {
        private final String id;
        private final Set<String> courseIds;
        private final List<LevelRule> levelRules;
        private final List<CourseRuleOutput> alternatives;
        private final String excludedGroupId;

        Group(
                String id,
                Set<String> courseIds,
                List<LevelRule> levelRules,
                List<CourseRuleOutput> alternatives,
                String excludedGroupId) {
            this.id = id;
            this.courseIds = Set.copyOf(courseIds);
            this.levelRules = List.copyOf(levelRules);
            this.alternatives = List.copyOf(alternatives);
            this.excludedGroupId = excludedGroupId;
        }

        public String getId() {
            return id;
        }

        public Set<String> getCourseIds() {
            return courseIds;
        }

        public List<LevelRule> getLevelRules() {
            return levelRules;
        }

        public List<CourseRuleOutput> getAlternatives() {
            return alternatives;
        }

        public String getExcludedGroupId() {
            return excludedGroupId;
        }
    }

    public static final class LevelRule {
        private final String subject;
        private final Set<Integer> levels;
        private final Set<String> excludedCourseIds;

        LevelRule(
                String subject,
                Set<Integer> levels,
                Set<String> excludedCourseIds) {
            this.subject = subject;
            this.levels = Set.copyOf(levels);
            this.excludedCourseIds = Set.copyOf(excludedCourseIds);
        }

        public String getSubject() {
            return subject;
        }

        public Set<Integer> getLevels() {
            return levels;
        }

        public Set<String> getExcludedCourseIds() {
            return excludedCourseIds;
        }
    }

    public static final class CreditLimit {
        private final Set<String> groups;
        private final Set<String> courseIds;
        private final Set<Integer> levels;
        private final String subject;
        private final double minCredits;
        private final double maxCredits;

        CreditLimit(
                Set<String> groups,
                Set<String> courseIds,
                Set<Integer> levels,
                String subject,
                double minCredits,
                double maxCredits) {
            this.groups = Set.copyOf(groups);
            this.courseIds = Set.copyOf(courseIds);
            this.levels = Set.copyOf(levels);
            this.subject = subject;
            this.minCredits = minCredits;
            this.maxCredits = maxCredits;
        }

        public Set<String> getGroups() {
            return groups;
        }

        public Set<String> getCourseIds() {
            return courseIds;
        }

        public Set<Integer> getLevels() {
            return levels;
        }

        public String getSubject() {
            return subject;
        }

        public double getMinCredits() {
            return minCredits;
        }

        public double getMaxCredits() {
            return maxCredits;
        }
    }
}
