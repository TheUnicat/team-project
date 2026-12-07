package use_case.search_course;

import java.util.List;

public interface SearchCourseInputBoundary {
    /**
     * Searches by exact course code or by code prefix and reports the matching codes.
     *
     * @param inputData the course ID to look up
     */
    void execute(SearchCourseInputData inputData);

    /**
     * Looks up the prerequisites of courses that are already in the plan and reports
     * the ones the catalog knows to the output boundary. Catalog failures are skipped quietly.
     *
     * @param courseIds the official course codes to look up
     */
    void loadPrerequisites(List<String> courseIds);

    /**
     * Looks up which courses list each given course as a prerequisite and reports them
     * to the output boundary. Catalog failures are skipped quietly.
     *
     * @param courseIds the official course codes to look up
     */
    void loadRequiredFor(List<String> courseIds);
}
