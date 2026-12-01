package use_case.delete_course;

public interface DeleteCourseOutputBoundary {
    /**
     * Reports a successful deletion.
     *
     * @param outputData the removed entry's position and course ID
     */
    void prepareSuccessView(DeleteCourseOutputData outputData);

    /**
     * Reports a failed deletion.
     *
     * @param errorMessage the message to display
     */
    void prepareFailView(String errorMessage);
}
