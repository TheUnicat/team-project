package use_case.search_course;

import entity.Course;

import java.io.UncheckedIOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;

/**
 * Searches the course catalog by exact code, by code prefix, or by words in the title.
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

        final List<Course> matches;
        try {
            if (FULL_COURSE_CODE.matcher(courseId).matches()) {
                matches = dataAccess.findCourseById(courseId).map(List::of)
                        .orElseGet(List::of);
            } else {
                matches = dataAccess.findCoursesByCodeOrTitle(courseId);
            }
        } catch (UncheckedIOException exception) {
            presenter.prepareFailView("Unable to reach the course catalog. Please try again.");
            return;
        }

        if (matches.isEmpty()) {
            presenter.prepareFailView("No courses found for " + courseId + ".");
            return;
        }

        final List<SearchCourseOutputData.Result> results = new ArrayList<>();
        final List<String> seen = new ArrayList<>();
        for (Course course : matches) {
            if (!seen.contains(course.getCourseId())) {
                seen.add(course.getCourseId());
                results.add(new SearchCourseOutputData.Result(
                        course.getCourseId(), course.getTitle(), course.getPrerequisiteText()));
            }
        }
        presenter.prepareSuccessView(SearchCourseOutputData.withDetails(results));
    }

    /** {@inheritDoc} */
    @Override
    public void loadPrerequisites(List<String> courseIds) {
        final Map<String, String> prerequisites = new LinkedHashMap<>();
        for (String requested : courseIds) {
            final String courseId = requested == null ? "" : requested.trim().toUpperCase(Locale.ROOT);
            if (courseId.isEmpty() || prerequisites.containsKey(courseId)) {
                continue;
            }
            try {
                dataAccess.findCourseById(courseId)
                        .ifPresent(course -> prerequisites.put(courseId, course.getPrerequisiteText()));
            } catch (UncheckedIOException exception) {
                // Hover text is optional, so an unreachable catalog only leaves it without prerequisites.
                break;
            }
        }
        if (!prerequisites.isEmpty()) {
            presenter.preparePrerequisitesView(prerequisites);
        }
    }


    /** {@inheritDoc} */
    @Override
    public void loadRequiredFor(List<String> courseIds) {
        final Map<String, List<String>> requiredFor = new LinkedHashMap<>();
        for (String requested : courseIds) {
            final String courseId = requested == null ? "" : requested.trim().toUpperCase(Locale.ROOT);
            if (courseId.isEmpty() || requiredFor.containsKey(courseId)) {
                continue;
            }
            try {
                requiredFor.put(courseId, List.copyOf(dataAccess.findCourseIdsRequiring(courseId)));
            } catch (UncheckedIOException exception) {
                // Hover text is optional, so an unreachable catalog only leaves this part out.
                break;
            }
        }
        if (!requiredFor.isEmpty()) {
            presenter.prepareRequiredForView(requiredFor);
        }
    }
}
