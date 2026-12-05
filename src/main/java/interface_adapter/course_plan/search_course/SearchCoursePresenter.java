package interface_adapter.course_plan.search_course;

import interface_adapter.course_plan.CoursePlanState;
import interface_adapter.course_plan.CoursePlanViewModel;
import interface_adapter.course_plan.SearchResultRow;
import use_case.search_course.SearchCourseOutputBoundary;
import use_case.search_course.SearchCourseOutputData;

import java.util.ArrayList;
import java.util.List;

public class SearchCoursePresenter
        implements SearchCourseOutputBoundary {

    private final CoursePlanViewModel viewModel;

    /**
     * Creates a presenter for course search results.
     *
     * @param viewModel the course plan view model to update
     */
    public SearchCoursePresenter(
            CoursePlanViewModel viewModel) {
        this.viewModel = viewModel;
    }

    /** {@inheritDoc} */
    @Override
    public void prepareSuccessView(
            SearchCourseOutputData outputData) {
        final CoursePlanState state = viewModel.getState();

        final List<SearchResultRow> rows = new ArrayList<>();
        for (SearchCourseOutputData.Result result : outputData.getResults()) {
            rows.add(new SearchResultRow(
                    result.getCourseId(), result.getTitle(), result.getPrerequisiteText()));
        }
        state.setSearchResults(rows);
        // With a single match there is nothing to choose, so select it for adding.
        state.setSelectedCourseId(rows.size() == 1 ? rows.get(0).getCourseId() : "");
        state.setSuccessMessage(rows.size() == 1
                ? rows.get(0).getCourseId() + " was found. Drag it onto the timetable to add it."
                : rows.size() + " courses match \"" + outputData.getQuery() + "\". Drag one onto the timetable to add it.");
        state.setErrorMessage("");

        viewModel.notifyStateChanged();
    }

    /** {@inheritDoc} */
    @Override
    public void prepareFailView(String errorMessage) {
        final CoursePlanState state = viewModel.getState();

        state.setSearchResults(List.of());
        state.setSelectedCourseId("");
        state.setSuccessMessage("");
        state.setErrorMessage(errorMessage);

        viewModel.notifyStateChanged();
    }
}
