package interface_adapter.course_plan.delete_course;

import use_case.delete_course.DeleteCourseInputBoundary;
import use_case.delete_course.DeleteCourseInputData;

/** Passes the selected plan position to the delete-course use case. */
public class DeleteCourseController {
    private final DeleteCourseInputBoundary interactor;

    /**
     * Creates the delete-course controller.
     *
     * @param interactor the delete-course input boundary
     */
    public DeleteCourseController(DeleteCourseInputBoundary interactor) {
        this.interactor = interactor;
    }

    /**
     * Requests deletion of the selected course plan entry.
     *
     * @param courseIndex the selected entry's zero-based position
     */
    public void execute(int courseIndex) {
        interactor.execute(new DeleteCourseInputData(courseIndex));
    }
}
