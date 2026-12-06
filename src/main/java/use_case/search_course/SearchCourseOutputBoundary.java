package use_case.search_course;

public interface SearchCourseOutputBoundary {
    /**
     * Presents the matching courses.
     *
     * @param outputData the matching course IDs
     */
    void prepareSuccessView(SearchCourseOutputData outputData);

    /**
     * Presents a course search error.
     *
     * @param errorMessage the message to display
     */
    void prepareFailView(String errorMessage);
}
