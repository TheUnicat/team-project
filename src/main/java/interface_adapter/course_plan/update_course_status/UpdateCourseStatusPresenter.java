package interface_adapter.course_plan.update_course_status;

import interface_adapter.course_plan.CoursePlanRow;
import interface_adapter.course_plan.CoursePlanState;
import interface_adapter.course_plan.CoursePlanViewModel;
import use_case.update_course_status.UpdateCourseStatusOutputBoundary;
import use_case.update_course_status.UpdateCourseStatusOutputData;

/** Reflects the stored status change in the course plan view model. */
public class UpdateCourseStatusPresenter implements UpdateCourseStatusOutputBoundary {
    private final CoursePlanViewModel viewModel;

    public UpdateCourseStatusPresenter(CoursePlanViewModel viewModel) {
        this.viewModel = viewModel;
    }

    @Override
    public void prepareSuccessView(UpdateCourseStatusOutputData outputData) {
        final CoursePlanState state = viewModel.getState();
        final CoursePlanRow row = state.updateCourseStatus(outputData.getCourseIndex(), outputData.getStatus());
        state.setSuccessMessage(row.getCourseId() + " marked " + row.getStatusLabel() + ".");
        state.setErrorMessage("");
        viewModel.notifyStateChanged();
    }

    @Override
    public void prepareFailView(String errorMessage) {
        final CoursePlanState state = viewModel.getState();
        state.setSuccessMessage("");
        state.setErrorMessage(errorMessage);
        viewModel.notifyStateChanged();
    }
}
