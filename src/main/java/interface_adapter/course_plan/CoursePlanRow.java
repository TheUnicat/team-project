package interface_adapter.course_plan;

import entity.CourseSession;
import entity.CourseStatus;

/** The display data for one entry in the course plan. */
public final class CoursePlanRow {
    private final String courseId;
    private final int studyYear;
    private final CourseSession session;
    private final CourseStatus status;

    public CoursePlanRow(String courseId, int studyYear, CourseSession session, CourseStatus status) {
        this.courseId = courseId;
        this.studyYear = studyYear;
        this.session = session;
        this.status = status;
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

    public String getStatusLabel() {
        return status == CourseStatus.COMPLETED ? "Completed" : "Planned";
    }

    CoursePlanRow withStatus(CourseStatus newStatus) {
        return new CoursePlanRow(courseId, studyYear, session, newStatus);
    }

    @Override
    public String toString() {
        return courseId + " | Year " + studyYear + " | " + session + " | " + getStatusLabel();
    }
}
