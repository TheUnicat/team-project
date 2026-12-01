package entity;

import java.util.Map;
import java.util.Set;

/**
 * Credit bounds for courses matching the given filters.
 */
public class CreditConstraint {
    private final Set<String> groups;
    private final Set<String> courseIds;
    private final Set<Integer> levels;
    private final String subject;
    private final double minCredits;
    private final double maxCredits;

    public CreditConstraint(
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

    /**
     * Checks the credit bounds for a proposed selection of courses.
     *
     * @param selection each selected course and its assigned group
     * @return whether matching credits fall within the bounds
     */
    public boolean isMetBy(Map<Course, String> selection) {
        double matchingCredits = matchingCredits(selection);
        return matchingCredits >= minCredits && matchingCredits <= maxCredits;
    }

    boolean isWithinMaximum(Map<Course, String> selection) {
        return matchingCredits(selection) <= maxCredits;
    }

    private double matchingCredits(Map<Course, String> selection) {
        double matchingCredits = 0.0;

        for (Map.Entry<Course, String> entry : selection.entrySet()) {
            Course course = entry.getKey();
            String groupId = entry.getValue();

            if ((groups.isEmpty() || groups.contains(groupId))
                    && (courseIds.isEmpty() || courseIds.contains(course.getCourseId()))
                    && (levels.isEmpty() || levels.contains(course.getYear() * 100))
                    && (subject.isEmpty() || course.getCourseId().startsWith(subject))) {
                matchingCredits += course.getCredits();
            }
        }

        return matchingCredits;
    }
}
