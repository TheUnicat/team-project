package use_case.search_course;

import java.util.ArrayList;
import java.util.List;

public class SearchCourseOutputData {

    /** One matching course, as plain text for the presenter. */
    public static class Result {
        private final String courseId;
        private final String title;
        private final String prerequisiteText;

        /**
         * Creates one search result.
         *
         * @param courseId the course code, such as {@code CSC148H1}
         * @param title the course title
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

    private final String query;
    private final List<Result> results;

    /**
     * Creates the successful course search result.
     *
     * @param query the search text, after trimming
     * @param results the matching courses in display order
     */
    public SearchCourseOutputData(String query, List<Result> results) {
        this.query = query;
        this.results = new ArrayList<>(results);
    }

    /**
     * Returns the search text.
     *
     * @return the trimmed search text
     */
    public String getQuery() {
        return query;
    }

    /**
     * Returns the matching courses.
     *
     * @return a copy of the results in display order
     */
    public List<Result> getResults() {
        return new ArrayList<>(results);
    }
}
