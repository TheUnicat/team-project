package use_case.track_graduation_progress;

import java.util.List;

/** One course or a nested group of course rules. */
public final class CourseRuleOutput {
    public enum Type {
        COURSE,
        ALL_OF,
        ANY_OF
    }

    private final Type type;
    private final String courseId;
    private final List<CourseRuleOutput> children;

    CourseRuleOutput(
            Type type,
            String courseId,
            List<CourseRuleOutput> children) {
        this.type = type;
        this.courseId = courseId;
        this.children = List.copyOf(children);
    }

    public Type getType() {
        return type;
    }

    public String getCourseId() {
        return courseId;
    }

    public List<CourseRuleOutput> getChildren() {
        return children;
    }
}
