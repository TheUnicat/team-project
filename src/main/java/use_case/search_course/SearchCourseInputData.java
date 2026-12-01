package use_case.search_course;

public class SearchCourseInputData {
    private final String courseId;

    /**
     * Creates a request to look up a course.
     *
     * @param courseId the course ID
     */
    public SearchCourseInputData(String courseId) {
        this.courseId = courseId;
    }

    /**
     * Returns the course ID.
     *
     * @return the requested course ID
     */
    public String getCourseId() {
        return courseId;
    }
}
