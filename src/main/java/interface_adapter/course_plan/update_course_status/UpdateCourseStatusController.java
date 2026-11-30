package interface_adapter.course_plan.update_course_status;

import entity.CourseStatus;
import use_case.update_course_status.UpdateCourseStatusInputBoundary;
import use_case.update_course_status.UpdateCourseStatusInputData;

public class UpdateCourseStatusController {
    private final UpdateCourseStatusInputBoundary interactor;

    public UpdateCourseStatusController(UpdateCourseStatusInputBoundary interactor) {
        this.interactor = interactor;
    }

    public void execute(int courseIndex, CourseStatus status) {
        interactor.execute(new UpdateCourseStatusInputData(courseIndex, status));
    }
}
