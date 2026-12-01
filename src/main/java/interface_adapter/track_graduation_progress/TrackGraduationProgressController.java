package interface_adapter.track_graduation_progress;

import use_case.track_graduation_progress.TrackGraduationProgressInputBoundary;
import use_case.track_graduation_progress.TrackGraduationProgressInputData;

import java.util.List;

/**
 * Submits the selected degree and programs for a graduation progress check.
 */
public class TrackGraduationProgressController {
    private final TrackGraduationProgressInputBoundary interactor;

    public TrackGraduationProgressController(
            TrackGraduationProgressInputBoundary interactor) {
        this.interactor = interactor;
    }

    /**
     * Starts a progress check for the student's selections.
     *
     * @param degreeId the selected degree ID
     * @param programIds the selected program IDs
     */
    public void checkProgress(String degreeId, List<String> programIds) {
        final TrackGraduationProgressInputData inputData =
                new TrackGraduationProgressInputData(degreeId, programIds);
        interactor.execute(inputData);
    }
}