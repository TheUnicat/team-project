package entity;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * A course requirement or a group of requirements.
 */
public class CourseCompletionRequirement {
    public enum Type {
        COURSE,
        ALL_OF,
        ANY_OF
    }

    private final Type type;
    private final String courseId;
    private final List<CourseCompletionRequirement> children;

    /**
     * Creates a requirement for one specific course.
     *
     * @param courseId the ID of the required course
     */
    public CourseCompletionRequirement(String courseId) {
        this.type = Type.COURSE;
        this.courseId = Objects.requireNonNull(courseId);
        this.children = List.of();
    }

    private CourseCompletionRequirement(Type type, List<CourseCompletionRequirement> children) {
        if (children.isEmpty()) {
            throw new IllegalArgumentException("A requirement group needs at least one child");
        }
        this.type = type;
        this.courseId = null;
        this.children = List.copyOf(children);
    }

    /**
     * Creates a group that requires every child.
     */
    public static CourseCompletionRequirement allOf(List<CourseCompletionRequirement> children) {
        return new CourseCompletionRequirement(Type.ALL_OF, children);
    }

    /**
     * Creates a group that requires at least one child.
     */
    public static CourseCompletionRequirement anyOfRequirements(List<CourseCompletionRequirement> children) {
        return new CourseCompletionRequirement(Type.ANY_OF, children);
    }

    /**
     * Creates a group of alternative courses from their IDs.
     */
    public static CourseCompletionRequirement anyOf(List<String> courseOptions) {
        List<CourseCompletionRequirement> children = new ArrayList<>();
        for (String option : courseOptions) {
            children.add(new CourseCompletionRequirement(option));
        }
        return anyOfRequirements(children);
    }

    public Type getType() {
        return type;
    }

    public List<CourseCompletionRequirement> getChildren() {
        return children;
    }

    /**
     * Returns the course ID of a COURSE requirement.
     */
    public String getCourseId() {
        if (type != Type.COURSE) {
            throw new IllegalStateException("Only a COURSE requirement has a course ID");
        }
        return courseId;
    }

    /**
     * Returns the IDs for a single course or a flat group of alternative courses.
     */
    public List<String> getCourseOptions() {
        if (type == Type.COURSE) {
            return List.of(courseId);
        }
        if (type != Type.ANY_OF) {
            throw new IllegalStateException("An ALL_OF group cannot be read as course options");
        }

        List<String> options = new ArrayList<>();
        for (CourseCompletionRequirement child : children) {
            options.add(child.getCourseId());
        }
        return List.copyOf(options);
    }

    /**
     * Finds the complete course combinations available for this requirement.
     *
     * @param availableCourseIds the course IDs that can be used
     * @return the course sets that each meet the requirement
     */
    public List<Set<String>> findMatchingCourseSets(Set<String> availableCourseIds) {
        switch (type) {
            case COURSE:
                return availableCourseIds.contains(courseId)
                        ? List.of(Set.of(courseId)) : List.of();
            case ANY_OF:
                List<Set<String>> options = new ArrayList<>();
                for (CourseCompletionRequirement child : children) {
                    options.addAll(child.findMatchingCourseSets(availableCourseIds));
                }
                return List.copyOf(options);
            case ALL_OF:
                List<Set<String>> combinations = List.of(Set.of());
                for (CourseCompletionRequirement child : children) {
                    List<Set<String>> childOptions =
                            child.findMatchingCourseSets(availableCourseIds);
                    List<Set<String>> next = new ArrayList<>();
                    for (Set<String> combination : combinations) {
                        for (Set<String> childOption : childOptions) {
                            Set<String> merged = new HashSet<>(combination);
                            merged.addAll(childOption);
                            next.add(Set.copyOf(merged));
                        }
                    }
                    combinations = next;
                }
                return List.copyOf(combinations);
            default:
                throw new IllegalStateException("Unknown requirement type: " + type);
        }
    }
}
