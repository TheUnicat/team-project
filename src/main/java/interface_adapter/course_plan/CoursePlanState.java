package interface_adapter.course_plan;

import entity.CourseStatus;

import java.util.ArrayList;
import java.util.List;

public class CoursePlanState {
    private final List<CoursePlanRow> plannedCourses =
            new ArrayList<>();

    private String successMessage = "";
    private String errorMessage = "";
    private List<String> matchingCourseIds = List.of();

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
}
