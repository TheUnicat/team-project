package interface_adapter.course_plan.search_course;

import interface_adapter.course_plan.CoursePlanState;
import interface_adapter.course_plan.CoursePlanViewModel;
import use_case.search_course.SearchCourseOutputBoundary;
import use_case.search_course.SearchCourseOutputData;

import java.util.List;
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
        final String message = matches.size() == 1
                ? matches.get(0) + " was found."
                : "Select a matching course.";
        viewUpdates.execute(() -> showResults(matches, message, ""));
    }

    /** {@inheritDoc} */
    @Override
    public void prepareFailView(String errorMessage) {
        viewUpdates.execute(() -> showResults(List.of(), "", errorMessage));
    }

    private void showResults(List<String> matches, String successMessage, String errorMessage) {
        final CoursePlanState state = viewModel.getState();
        state.setMatchingCourseIds(matches);
        state.setSuccessMessage(successMessage);
        state.setErrorMessage(errorMessage);
        viewModel.notifyStateChanged();
    }
}
