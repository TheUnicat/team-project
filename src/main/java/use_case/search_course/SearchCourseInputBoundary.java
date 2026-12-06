package use_case.search_course;

public interface SearchCourseInputBoundary {
    /**
     * Searches by exact course code or by code prefix and reports the matching codes.
     *
     * @param inputData the course ID to look up
     */
    void execute(SearchCourseInputData inputData);
}
