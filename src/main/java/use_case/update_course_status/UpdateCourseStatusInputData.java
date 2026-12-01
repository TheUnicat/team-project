package use_case.update_course_status;

import entity.CourseStatus;

/** Identifies the plan entry and its requested status. */
public final class UpdateCourseStatusInputData {
    private final int courseIndex;
    private final CourseStatus status;

    public UpdateCourseStatusInputData(int courseIndex, CourseStatus status) {
        this.courseIndex = courseIndex;
        this.status = status;
    }

    public int getCourseIndex() {
        return courseIndex;
    }

    public CourseStatus getStatus() {
        return status;
    }
}
