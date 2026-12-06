package use_case.search_course;

import java.util.List;

public class SearchCourseOutputData {
    private final List<String> courseIds;

    /**
     * Creates the successful course search result.
     *
     * @param courseIds the matching official course IDs
     */
    public SearchCourseOutputData(List<String> courseIds) {
        this.courseIds = List.copyOf(courseIds);
    }

    /**
     * Returns the candidate course IDs.
     *
     * @return the matching official course IDs
     */
    public List<String> getCourseIds() {
        return courseIds;
    }
}
