package use_case.search_course;

public class SearchCourseOutputData {
    private final String courseId;

    /**
     * Creates the successful course search result.
     *
     * @param courseId the course ID
     */
    public SearchCourseOutputData(String courseId) {
        this.courseId = courseId;
    }

    /**
     * Returns the course ID.
     *
     * @return the matching course ID
     */
    public String getCourseId() {
        return courseId;
    }
}
