package interface_adapter.course_plan;

import entity.CourseStatus;

import java.util.ArrayList;
import java.util.List;

public class CoursePlanState {
    private final List<CoursePlanRow> plannedCourses =
            new ArrayList<>();

    private String successMessage = "";
    private String errorMessage = "";
    private String selectedCourseId = "";
    private final List<SearchResultRow> searchResults = new ArrayList<>();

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

    /**
     * Returns the courses from the latest search.
     *
     * @return a copy of the results in display order
     */
    public List<SearchResultRow> getSearchResults() {
        return new ArrayList<>(searchResults);
    }

    /**
     * Replaces the courses from the latest search.
     *
     * @param results the new results in display order
     */
    public void setSearchResults(List<SearchResultRow> results) {
        searchResults.clear();
        searchResults.addAll(results);
    }

    public String getSelectedCourseId() {
        return selectedCourseId;
    }

    public void setSelectedCourseId(String selectedCourseId) {
        this.selectedCourseId = selectedCourseId;
    }
}
