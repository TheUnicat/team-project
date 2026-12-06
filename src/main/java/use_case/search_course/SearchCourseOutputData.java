package use_case.search_course;

import java.util.ArrayList;
import java.util.List;

public class SearchCourseOutputData {

    /** One matching course as plain text for the presenter. */
    public static class Result {
        private final String courseId;
        private final String title;
        private final String prerequisiteText;

        /**
         * Creates one search result.
         *
         * @param courseId the official course code, such as {@code CSC148H1}
         * @param title the course title, empty if the catalog did not provide one
         * @param prerequisiteText the calendar's prerequisite sentence, empty if none
         */
        public Result(String courseId, String title, String prerequisiteText) {
            this.courseId = courseId;
            this.title = title;
            this.prerequisiteText = prerequisiteText;
        }

        public String getCourseId() {
            return courseId;
        }

        public String getTitle() {
            return title;
        }

        public String getPrerequisiteText() {
            return prerequisiteText;
        }
    }

    private final List<String> courseIds;
    private final List<Result> results;

    /**
     * Creates the successful search result from course codes only.
     *
     * @param courseIds the matching official course codes
     */
    public SearchCourseOutputData(List<String> courseIds) {
        this(codesOnly(courseIds), courseIds);
    }

    private SearchCourseOutputData(List<Result> results, List<String> courseIds) {
        this.results = List.copyOf(results);
        this.courseIds = List.copyOf(courseIds);
    }

    /**
     * Creates the successful search result with titles and prerequisites.
     *
     * @param results the matching courses in display order
     * @return the output data, whose course codes follow the same order
     */
    public static SearchCourseOutputData withDetails(List<Result> results) {
        final List<String> ids = new ArrayList<>();
        for (Result result : results) {
            ids.add(result.getCourseId());
        }
        return new SearchCourseOutputData(results, ids);
    }

    private static List<Result> codesOnly(List<String> courseIds) {
        final List<Result> rows = new ArrayList<>();
        for (String courseId : courseIds) {
            rows.add(new Result(courseId, "", ""));
        }
        return rows;
    }

    /**
     * Returns the matching course codes.
     *
     * @return the matching official course codes
     */
    public List<String> getCourseIds() {
        return courseIds;
    }

    /**
     * Returns the matching courses with their titles and prerequisites.
     *
     * @return the results in the same order as {@link #getCourseIds()}
     */
    public List<Result> getResults() {
        return results;
    }
}
