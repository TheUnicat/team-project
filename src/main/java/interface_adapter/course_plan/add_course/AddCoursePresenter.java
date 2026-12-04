package interface_adapter.course_plan.add_course;

import interface_adapter.course_plan.CoursePlanRow;
import interface_adapter.course_plan.CoursePlanState;
import interface_adapter.course_plan.CoursePlanViewModel;
import java.util.List;
import use_case.add_course.AddCourseOutputBoundary;
import use_case.add_course.AddCourseOutputData;

public class AddCoursePresenter implements AddCourseOutputBoundary {

  private final CoursePlanViewModel viewModel;

  /**
   * Creates a presenter for add-course results.
   *
   * @param viewModel the course plan view model to update
   */
  public AddCoursePresenter(CoursePlanViewModel viewModel) {
    this.viewModel = viewModel;
  }

  /** {@inheritDoc} */
  @Override
  public void prepareSuccessView(AddCourseOutputData outputData) {
    final CoursePlanState state = viewModel.getState();

    state.addPlannedCourse(
      new CoursePlanRow(
        outputData.getCourseId(),
        outputData.getStudyYear(),
        outputData.getSession(),
        outputData.getStatus()
      )
    );
    state.setSuccessMessage(
      outputData.getCourseId() + " was added successfully."
    );
    state.setErrorMessage("");

    viewModel.notifyStateChanged();
  }

  /** {@inheritDoc} */
  @Override
  public void prepareFailView(String errorMessage) {
    final CoursePlanState state = viewModel.getState();

    state.setSuccessMessage("");
    state.setErrorMessage(errorMessage);

    viewModel.notifyStateChanged();
  }

  /** {@inheritDoc} */
  @Override
  public void preparePlanLoadedView(List<AddCourseOutputData> courses) {
    final CoursePlanState state = new CoursePlanState();
    for (AddCourseOutputData course : courses) {
      state.addPlannedCourse(
        new CoursePlanRow(
          course.getCourseId(),
          course.getStudyYear(),
          course.getSession(),
          course.getStatus()
        )
      );
    }
    viewModel.setState(state);
    viewModel.notifyStateChanged();
  }
}
