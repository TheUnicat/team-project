package use_case.add_course;

public interface AddCourseOutputBoundary {

    /**
     * Presents the added course.
     *
     * @param outputData the saved course placement
     */
    void prepareSuccessView(AddCourseOutputData outputData);

    /**
     * Presents an add-course error.
     *
     * @param errorMessage the message to display
     */
    void prepareFailView(String errorMessage);
}
