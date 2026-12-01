package use_case.add_course;

import entity.PlannedCourse;

/**
 * Adds a course to the plan for the selected study year and session.
 */
public class AddCourseInteractor
        implements AddCourseInputBoundary {

    private final AddCourseDataAccessInterface dataAccess;
    private final AddCourseOutputBoundary presenter;

    /**
     * Creates the add-course use case.
     *
     * @param dataAccess the course plan storage
     * @param presenter the output boundary for the result
     */
    public AddCourseInteractor(
            AddCourseDataAccessInterface dataAccess,
            AddCourseOutputBoundary presenter) {
        this.dataAccess = dataAccess;
        this.presenter = presenter;
    }

    /** {@inheritDoc} */
    @Override
    public void execute(AddCourseInputData inputData) {

        final PlannedCourse plannedCourse =
                new PlannedCourse(
                        inputData.getCourseId(),
                        inputData.getStudyYear(),
                        inputData.getSession());

        dataAccess.save(plannedCourse);

        final AddCourseOutputData outputData =
                new AddCourseOutputData(
                        plannedCourse.getCourseId(),
                        plannedCourse.getStudyYear(),
                        plannedCourse.getSession(),
                        plannedCourse.getStatus());

        presenter.prepareSuccessView(outputData);
    }
}
