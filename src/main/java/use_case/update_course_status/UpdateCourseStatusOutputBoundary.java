package use_case.update_course_status;

public interface UpdateCourseStatusOutputBoundary {
    void prepareSuccessView(UpdateCourseStatusOutputData outputData);

    void prepareFailView(String errorMessage);
}
