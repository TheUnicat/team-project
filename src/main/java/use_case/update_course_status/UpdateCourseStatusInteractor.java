package use_case.update_course_status;

import entity.CourseStatus;

/** Applies a status change and reports the result. */
public class UpdateCourseStatusInteractor implements UpdateCourseStatusInputBoundary {
    private final UpdateCourseStatusDataAccessInterface dataAccess;
    private final UpdateCourseStatusOutputBoundary presenter;

    public UpdateCourseStatusInteractor(UpdateCourseStatusDataAccessInterface dataAccess,
                                        UpdateCourseStatusOutputBoundary presenter) {
        this.dataAccess = dataAccess;
        this.presenter = presenter;
    }

    /** {@inheritDoc} */
    @Override
    public void execute(UpdateCourseStatusInputData inputData) {
        final int courseIndex = inputData.getCourseIndex();
        final CourseStatus status = inputData.getStatus();
        if (status == null) {
            presenter.prepareFailView("Select a valid course status.");
            return;
        }
        if (!dataAccess.updateCourseStatus(courseIndex, status)) {
            presenter.prepareFailView("Select a course in the plan to update.");
            return;
        }
        presenter.prepareSuccessView(new UpdateCourseStatusOutputData(courseIndex, status));
    }
}
