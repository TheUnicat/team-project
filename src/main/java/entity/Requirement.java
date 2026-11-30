package entity;

import java.util.List;

/**
 * A requirement satisfied by completing any one of its course options.
 */
public class Requirement {
    private final List<String> courseOptions;

    /**
     * Creates a requirement for one specific course.
     *
     * @param courseId the ID of the required course
     */
    public Requirement(String courseId) {
        this(List.of(courseId));
    }

    private Requirement(List<String> courseOptions) {
        if (courseOptions.isEmpty()) {
            throw new IllegalArgumentException("A requirement needs at least one course option");
        }
        this.courseOptions = List.copyOf(courseOptions);
    }

    /**
     * Creates one requirement with alternative courses.
     *
     * @param courseOptions the IDs of courses that can satisfy the requirement
     * @return a requirement satisfied by any one of the listed courses
     */
    public static Requirement anyOf(List<String> courseOptions) {
        return new Requirement(courseOptions);
    }

    /**
     * Returns the course options that can satisfy this requirement.
     *
     * @return the immutable list of course options
     */
    public List<String> getCourseOptions() {
        return courseOptions;
    }

}
