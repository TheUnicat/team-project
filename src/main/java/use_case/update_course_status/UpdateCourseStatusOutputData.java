package use_case.update_course_status;

import entity.CourseStatus;

/** Describes the status change applied to a plan entry. */
public final class UpdateCourseStatusOutputData {
    private final int courseIndex;
    private final CourseStatus status;

    public UpdateCourseStatusOutputData(int courseIndex, CourseStatus status) {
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
