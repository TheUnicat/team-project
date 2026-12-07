package use_case.search_course;

import java.util.Map;

public interface SearchCourseOutputBoundary {
    /**
     * Presents the matching courses.
     *
     * @param outputData the matching course IDs
     */
    void prepareSuccessView(SearchCourseOutputData outputData);

    /**
     * Presents a course search error.
     *
     * @param errorMessage the message to display
     */
    void prepareFailView(String errorMessage);

    /**
     * Presents prerequisites for courses in the plan.
     *
     * @param prerequisitesByCourseId each course code with its prerequisite sentence, empty if it has none
     */
    void preparePrerequisitesView(Map<String, String> prerequisitesByCourseId);
}
