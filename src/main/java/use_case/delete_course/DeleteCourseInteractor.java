package use_case.delete_course;

import entity.PlannedCourse;

import java.util.Optional;

/**
 * Removes one planned course and reports the result.
 */
public class DeleteCourseInteractor implements DeleteCourseInputBoundary {
    private final DeleteCourseDataAccessInterface dataAccess;
    private final DeleteCourseOutputBoundary presenter;

    /**
     * Creates the delete-course use case.
     *
     * @param dataAccess the course plan storage
     * @param presenter the output boundary for the result
     */
    public DeleteCourseInteractor(DeleteCourseDataAccessInterface dataAccess,
                                  DeleteCourseOutputBoundary presenter) {
        this.dataAccess = dataAccess;
        this.presenter = presenter;
    }

    /** {@inheritDoc} */
    @Override
    public void execute(DeleteCourseInputData inputData) {
        final int courseIndex = inputData.getCourseIndex();
        final Optional<PlannedCourse> removedCourse = dataAccess.deleteCourseAt(courseIndex);

        if (removedCourse.isEmpty()) {
            presenter.prepareFailView("Select a planned course to delete.");
            return;
        }

        presenter.prepareSuccessView(
                new DeleteCourseOutputData(courseIndex, removedCourse.get().getCourseId()));
    }
}
