package use_case.update_course_status;

public interface UpdateCourseStatusInputBoundary {
    /** Applies the requested status to one entry in the course plan. */
    void execute(UpdateCourseStatusInputData inputData);
}
