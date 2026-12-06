package use_case.search_course;

public class SearchCourseInputData {
    private final String courseId;

    /**
     * Creates a request to look up a course.
     *
     * @param courseId a full course code or a code prefix
     */
    public SearchCourseInputData(String courseId) {
        this.courseId = courseId;
    }

    /**
     * Returns the search text as entered.
     *
     * @return the full course code or prefix to search for
     */
    public String getCourseId() {
        return courseId;
    }
}
