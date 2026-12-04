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
     * Submits a course lookup.
     *
     * @param courseId a full course code or a code prefix
     */
    public void execute(String courseId) {
        interactor.execute(
                new SearchCourseInputData(courseId));
    }
}
