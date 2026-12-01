package use_case.search_course;

public interface SearchCourseInputBoundary {
    /**
     * Looks up a course and reports the result to the output boundary.
     *
     * @param inputData the course ID to look up
     */
    void execute(SearchCourseInputData inputData);
}
