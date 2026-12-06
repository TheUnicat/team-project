package use_case.search_course;

import entity.Course;

import java.io.UncheckedIOException;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Searches the course catalog by exact code or by code prefix.
 */
public class SearchCourseInteractor
        implements SearchCourseInputBoundary {

    private static final Pattern FULL_COURSE_CODE = Pattern.compile("[A-Z]{3}[A-Z0-9]\\d{2}[HY]\\d");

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
        final String courseId = inputData.getCourseId()
                .trim()
                .toUpperCase(Locale.ROOT);

        if (courseId.isEmpty()) {
            presenter.prepareFailView("Please enter a course code.");
            return;
        }

        final List<String> matches;
        try {
            if (FULL_COURSE_CODE.matcher(courseId).matches()) {
                matches = dataAccess.findCourseById(courseId).map(Course::getCourseId).map(List::of)
                        .orElseGet(List::of);
            } else {
                matches = dataAccess.findCourseIdsByPrefix(courseId);
            }
        } catch (UncheckedIOException exception) {
            presenter.prepareFailView("Unable to reach the course catalog. Please try again.");
            return;
        }

        if (matches.isEmpty()) {
            presenter.prepareFailView("No courses found for " + courseId + ".");
            return;
        }

        presenter.prepareSuccessView(new SearchCourseOutputData(matches));
    }
}
