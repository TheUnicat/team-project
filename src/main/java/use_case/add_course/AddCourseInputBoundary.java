package use_case.add_course;

public interface AddCourseInputBoundary {
    /**
     * Adds a course to the plan for the selected year and session.
     *
     * @param inputData the course ID, study year, and session
     */
    void execute(AddCourseInputData inputData);
}
