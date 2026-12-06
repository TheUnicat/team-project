package use_case.search_course;

import entity.Course;

import java.util.ArrayList;
import java.util.List;

/**
 * Searches the course catalog by code prefix or title and reports the matching courses.
 */
public class SearchCourseInteractor
        implements SearchCourseInputBoundary {

    private final SearchCourseDataAccessInterface dataAccess;
    private final SearchCourseOutputBoundary presenter;

    /**
     * Creates the course search use case.
     *
     * @param dataAccess the course catalog
     * @param presenter the output boundary for the result
     */
    public SearchCourseInteractor(
            SearchCourseDataAccessInterface dataAccess,
            SearchCourseOutputBoundary presenter) {
        this.dataAccess = dataAccess;
        this.presenter = presenter;
    }

    /** {@inheritDoc} */
    @Override
    public void execute(SearchCourseInputData inputData) {
        final String query = inputData.getQuery() == null ? "" : inputData.getQuery().trim();

        if (query.isEmpty()) {
            presenter.prepareFailView("Type a course code or title to search.");
            return;
        }

        final List<Course> courses;
        try {
            courses = dataAccess.searchCourses(query);
        }
        catch (RuntimeException e) {
            presenter.prepareFailView("Could not reach the course catalog. Check your connection and try again.");
            return;
        }

        if (courses.isEmpty()) {
            presenter.prepareFailView("No courses match \"" + query + "\".");
            return;
        }

        final List<SearchCourseOutputData.Result> results = new ArrayList<>();
        for (Course course : courses) {
            results.add(new SearchCourseOutputData.Result(
                    course.getCourseId(), course.getTitle(), course.getPrerequisiteText()));
        }
        presenter.prepareSuccessView(new SearchCourseOutputData(query, results));
    }
}
