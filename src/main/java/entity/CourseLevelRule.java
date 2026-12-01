package entity;

import java.util.Set;

/**
 * Determines whether a course matches a subject and catalog level.
 */
public class CourseLevelRule {
    private final String subject;
    private final Set<Integer> levels;
    private final Set<String> excludedCourseIds;

    public CourseLevelRule(
            String subject, Set<Integer> levels, Set<String> excludedCourseIds) {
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

    /**
     * Returns whether the course is eligible under this rule.
     */
    public boolean matches(Course course) {
        String courseId = course.getCourseId();
        return courseId.startsWith(subject)
                && levels.contains(course.getYear() * 100)
                && !excludedCourseIds.contains(courseId);
    }
}
