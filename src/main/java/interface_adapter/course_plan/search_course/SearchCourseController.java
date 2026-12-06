package interface_adapter.course_plan.search_course;

import use_case.search_course.SearchCourseInputBoundary;
import use_case.search_course.SearchCourseInputData;

public class SearchCourseController {
    private final SearchCourseInputBoundary interactor;

    /**
     * Creates the course search controller.
     *
     * @param interactor the course search input boundary
     */
    public SearchCourseController(
            SearchCourseInputBoundary interactor) {
        this.interactor = interactor;
    }

    /**
     * Submits a course search.
     *
     * @param query a code prefix such as {@code CSC1} or words from a title
     */
    public void execute(String query) {
        interactor.execute(
                new SearchCourseInputData(query));
    }
}
