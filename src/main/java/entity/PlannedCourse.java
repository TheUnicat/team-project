package entity;

import java.util.Objects;

/**
 * Places a course in a specific study year and session.
 */
public class PlannedCourse {
    private final String courseId;
    private final int studyYear;
    private final CourseSession session;
    private final CourseStatus status;

    public PlannedCourse(
            String courseId,
            int studyYear,
            CourseSession session) {
        this(courseId, studyYear, session, CourseStatus.PLANNED);
    }

    private PlannedCourse(String courseId, int studyYear, CourseSession session, CourseStatus status) {
        this.courseId = courseId;
        this.studyYear = studyYear;
        this.session = session;
        this.status = Objects.requireNonNull(status);
    }

    public String getCourseId() {
        return courseId;
    }

    public int getStudyYear() {
        return studyYear;
    }

    public CourseSession getSession() {
        return session;
    }

    public CourseStatus getStatus() {
        return status;
    }

    /** Creates a copy with the new status and the same course placement. */
    PlannedCourse withStatus(CourseStatus newStatus) {
        return new PlannedCourse(courseId, studyYear, session, newStatus);
    }
}
