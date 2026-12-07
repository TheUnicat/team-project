package interface_adapter.course_plan;

import entity.CourseStatus;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CoursePlanState {
    private final List<CoursePlanRow> plannedCourses =
            new ArrayList<>();

    private String successMessage = "";
    private String errorMessage = "";
    private List<String> matchingCourseIds = List.of();
    private List<SearchResultRow> searchResults = List.of();
    private final Map<String, String> prerequisites = new HashMap<>();

    public List<CoursePlanRow> getPlannedCourses() {
        return new ArrayList<>(plannedCourses);
    }

    public void addPlannedCourse(CoursePlanRow course) {
        plannedCourses.add(course);
    }

    /** Updates one display row at the same position as its entry in the plan. */
    public CoursePlanRow updateCourseStatus(int courseIndex, CourseStatus status) {
        final CoursePlanRow updated = plannedCourses.get(courseIndex).withStatus(status);
        plannedCourses.set(courseIndex, updated);
        return updated;
    }

    /**
     * Removes the displayed row at the deleted entry's original plan position.
     *
     * @param courseIndex the entry's zero-based position before deletion
     */
    public void removePlannedCourseAt(int courseIndex) {
        plannedCourses.remove(courseIndex);
    }

    public String getSuccessMessage() {
        return successMessage;
    }

    public void setSuccessMessage(String successMessage) {
        this.successMessage = successMessage;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }

    /** @return the immutable candidate list from the latest search */
    public List<String> getMatchingCourseIds() {
        return matchingCourseIds;
    }

    public void setMatchingCourseIds(List<String> matchingCourseIds) {
        this.matchingCourseIds = List.copyOf(matchingCourseIds);
    }

    /**
     * Returns the latest search results with titles and prerequisites, for the draggable list.
     *
     * @return the results in the same order as {@link #getMatchingCourseIds()}
     */
    /**
     * Returns the prerequisite sentence of each course looked up so far, keyed by upper-case
     * course code. An empty sentence means the calendar lists no prerequisites.
     *
     * @return a copy of the known prerequisites
     */
    public Map<String, String> getPrerequisites() {
        return Map.copyOf(prerequisites);
    }

    /**
     * Remembers prerequisites for the timetable's hover text.
     *
     * @param prerequisitesByCourseId each course code with its prerequisite sentence
     */
    public void addPrerequisites(Map<String, String> prerequisitesByCourseId) {
        prerequisitesByCourseId.forEach((courseId, text) -> prerequisites.put(courseId.toUpperCase(), text));
    }

    public List<SearchResultRow> getSearchResults() {
        return searchResults;
    }

    /**
     * Replaces the latest search results.
     *
     * @param searchResults the results in display order
     */
    public void setSearchResults(List<SearchResultRow> searchResults) {
        this.searchResults = List.copyOf(searchResults);
    }
}
