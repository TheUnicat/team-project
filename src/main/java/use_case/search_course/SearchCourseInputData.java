package use_case.search_course;

public class SearchCourseInputData {
    private final String query;

    /**
     * Creates a course search request.
     *
     * @param query a code prefix such as {@code CSC1} or words from a title such as {@code calculus}
     */
    public SearchCourseInputData(String query) {
        this.query = query;
    }

    /**
     * Returns the search text.
     *
     * @return the text the student typed
     */
    public String getQuery() {
        return query;
    }
}
