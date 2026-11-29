package use_case.add_course;

import entity.CourseSession;

public class AddCourseOutputData {
    private final String courseId;
    private final int studyYear;
    private final CourseSession session;

    /**
     * Creates the result of adding a course.
     *
     * @param courseId the course ID
     * @param studyYear the selected study year
     * @param session the selected session
     */
    public AddCourseOutputData(
            String courseId,
            int studyYear,
            CourseSession session) {
        this.courseId = courseId;
        this.studyYear = studyYear;
        this.session = session;
    }

    /**
     * Returns the course ID.
     *
     * @return the added course ID
     */
    public String getCourseId() {
        return courseId;
    }

    /**
     * Returns the study year.
     *
     * @return the year selected for the course
     */
    public int getStudyYear() {
        return studyYear;
    }

    /**
     * Returns the session.
     *
     * @return the session selected for the course
     */
    public CourseSession getSession() {
        return session;
    }
}
