package use_case.search_course;

public interface SearchCourseOutputBoundary {
    /**
     * Presents the matching course.
     *
     * @param outputData the matching course ID
     */
    void prepareSuccessView(SearchCourseOutputData outputData);

    /**
     * Presents a course search error.
     *
     * @param errorMessage the message to display
     */
    void prepareFailView(String errorMessage);
}
