package interface_adapter.course_plan.search_course;

import interface_adapter.course_plan.CoursePlanState;
import interface_adapter.course_plan.CoursePlanViewModel;
import interface_adapter.course_plan.SearchResultRow;
import use_case.search_course.SearchCourseOutputBoundary;
import use_case.search_course.SearchCourseOutputData;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Executor;

/** Publishes search results on the view update executor. */
public class SearchCoursePresenter
        implements SearchCourseOutputBoundary {

    private final CoursePlanViewModel viewModel;
    private final Executor viewUpdates;

    /**
     * Creates a presenter for course search results.
     *
     * @param viewModel the course plan view model to update
     * @param viewUpdates the executor that delivers view model updates
     */
    public SearchCoursePresenter(
            CoursePlanViewModel viewModel, Executor viewUpdates) {
        this.viewModel = viewModel;
        this.viewUpdates = viewUpdates;
    }

    /** {@inheritDoc} */
    @Override
    public void prepareSuccessView(
            SearchCourseOutputData outputData) {
        final List<String> matches = outputData.getCourseIds();
        final List<SearchResultRow> rows = new ArrayList<>();
        for (SearchCourseOutputData.Result result : outputData.getResults()) {
            rows.add(new SearchResultRow(
                    result.getCourseId(), result.getTitle(), result.getPrerequisiteText()));
        }
        final String message = matches.size() == 1
                ? matches.get(0) + " was found. Drag it onto the timetable, or choose a year and session."
                : "Drag a matching course onto the timetable, or select one to add.";
        viewUpdates.execute(() -> showResults(matches, rows, message, ""));
    }

    /** {@inheritDoc} */
    @Override
    public void prepareFailView(String errorMessage) {
        viewUpdates.execute(() -> showResults(List.of(), List.of(), "", errorMessage));
    }

    private void showResults(List<String> matches, List<SearchResultRow> rows,
                             String successMessage, String errorMessage) {
        final CoursePlanState state = viewModel.getState();
        state.setMatchingCourseIds(matches);
        state.setSearchResults(rows);
        // Results that came with a title also came with their prerequisites, so keep them for hover text.
        for (SearchResultRow row : rows) {
            if (!row.getTitle().isEmpty()) {
                state.addPrerequisites(Map.of(row.getCourseId(), row.getPrerequisiteText()));
            }
        }
        state.setSuccessMessage(successMessage);
        state.setErrorMessage(errorMessage);
        viewModel.notifyStateChanged();
    }

    /** {@inheritDoc} */
    @Override
    public void preparePrerequisitesView(Map<String, String> prerequisitesByCourseId) {
        final Map<String, String> copy = Map.copyOf(prerequisitesByCourseId);
        viewUpdates.execute(() -> {
            viewModel.getState().addPrerequisites(copy);
            viewModel.notifyStateChanged();
        });
    }


    /** {@inheritDoc} */
    @Override
    public void prepareRequiredForView(Map<String, List<String>> requiredForByCourseId) {
        final Map<String, List<String>> copy = Map.copyOf(requiredForByCourseId);
        viewUpdates.execute(() -> {
            viewModel.getState().addRequiredFor(copy);
            viewModel.notifyStateChanged();
        });
    }
}
