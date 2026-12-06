package interface_adapter.course_plan.export_timetable_pdf;

import interface_adapter.course_plan.CoursePlanState;
import interface_adapter.course_plan.CoursePlanViewModel;
import use_case.export_timetable_pdf.ExportTimetablePdfOutputBoundary;
import use_case.export_timetable_pdf.ExportTimetablePdfOutputData;

public class ExportTimetablePdfPresenter implements ExportTimetablePdfOutputBoundary {
    private final CoursePlanViewModel viewModel;

    public ExportTimetablePdfPresenter(CoursePlanViewModel viewModel) {
        this.viewModel = viewModel;
    }

    @Override
    public void prepareSuccessView(ExportTimetablePdfOutputData outputData) {
        final CoursePlanState state = viewModel.getState();
        state.setErrorMessage("");
        state.setSuccessMessage("Timetable saved to " + outputData.getSavedPath());
        viewModel.notifyStateChanged();
    }

    @Override
    public void prepareFailView() {
        final CoursePlanState state = viewModel.getState();
        state.setSuccessMessage("");
        state.setErrorMessage("Could not save the timetable PDF. Choose another location or try again.");
        viewModel.notifyStateChanged();
    }
}
