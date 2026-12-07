package interface_adapter.course_plan.search_course;

import use_case.search_course.SearchCourseInputBoundary;
import use_case.search_course.SearchCourseInputData;

import java.util.List;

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

    /**
     * Requests the prerequisites of courses already in the plan, for their hover text.
     *
     * @param courseIds the official course codes
     */
    public void loadPrerequisites(List<String> courseIds) {
        interactor.loadPrerequisites(courseIds);
    }


    /**
     * Requests, for hover text, the courses that list each given course as a prerequisite.
     *
     * @param courseIds the official course codes
     */
    public void loadRequiredFor(List<String> courseIds) {
        interactor.loadRequiredFor(courseIds);
    }
}
