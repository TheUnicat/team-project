package use_case.delete_course;

public interface DeleteCourseInputBoundary {
    /**
     * Deletes one entry from the course plan.
     *
     * @param inputData the request containing the entry's position
     */
    void execute(DeleteCourseInputData inputData);
}
