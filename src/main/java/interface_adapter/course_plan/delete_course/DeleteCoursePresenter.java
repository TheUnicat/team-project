package interface_adapter.course_plan.delete_course;

import interface_adapter.course_plan.CoursePlanState;
import interface_adapter.course_plan.CoursePlanViewModel;
import use_case.delete_course.DeleteCourseOutputBoundary;
import use_case.delete_course.DeleteCourseOutputData;

/** Updates the course plan view model after a deletion attempt. */
public class DeleteCoursePresenter implements DeleteCourseOutputBoundary {
    private final CoursePlanViewModel viewModel;

    /**
     * Creates the presenter for deletion results.
     *
     * @param viewModel the course plan view model to update
     */
    public DeleteCoursePresenter(CoursePlanViewModel viewModel) {
        this.viewModel = viewModel;
    }

    /** {@inheritDoc} */
    @Override
    public void prepareSuccessView(DeleteCourseOutputData outputData) {
        final CoursePlanState state = viewModel.getState();
        state.removePlannedCourseAt(outputData.getCourseIndex());
        state.setSuccessMessage(outputData.getCourseId() + " was removed from the plan.");
        state.setErrorMessage("");
        viewModel.notifyStateChanged();
    }

    /** {@inheritDoc} */
    @Override
    public void prepareFailView(String errorMessage) {
        final CoursePlanState state = viewModel.getState();
        state.setSuccessMessage("");
        state.setErrorMessage(errorMessage);
        viewModel.notifyStateChanged();
    }
}
