package interface_adapter.track_graduation_progress;

import use_case.track_graduation_progress.GraduationTargetProgress;
import use_case.track_graduation_progress.RequirementProgress;
import use_case.track_graduation_progress.TrackGraduationProgressOutputBoundary;
import use_case.track_graduation_progress.TrackGraduationProgressOutputData;

import java.util.ArrayList;
import java.util.List;

/**
 * Formats the selected program's requirement results for display.
 */
public class TrackGraduationProgressPresenter
        implements TrackGraduationProgressOutputBoundary {

    private final TrackGraduationProgressViewModel viewModel;
    private final String programId;

    public TrackGraduationProgressPresenter(
            TrackGraduationProgressViewModel viewModel, String programId) {
        this.viewModel = viewModel;
        this.programId = programId;
    }

    @Override
    public void prepareSuccessView(TrackGraduationProgressOutputData outputData) {
        for (GraduationTargetProgress program : outputData.getProgramProgress()) {
            if (programId.equals(program.getTargetId())
                    && program.areRequirementsAvailable()) {
                List<String> rows = new ArrayList<>();

                for (RequirementProgress requirement : program.getRequirements()) {
                    String courses = String.join(" or ", requirement.getCourseOptions());
                    rows.add(courses + " — " + toDisplayText(requirement.getStatus()));
                }

                viewModel.setRequirementRows(rows);
                return;
            }
        }

        viewModel.setRequirementRows(List.of("Requirements unavailable"));
    }

    private static String toDisplayText(RequirementProgress.Status status) {
        switch (status) {
            case SATISFIED:
                return "Satisfied";
            case EXPECTED:
                return "Projected";
            case MISSING:
                return "Outstanding";
            default:
                throw new IllegalArgumentException("Unexpected status: " + status);
        }
    }
}