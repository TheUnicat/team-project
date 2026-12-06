package use_case.add_course;

import java.util.List;

public interface AddCourseOutputBoundary {
  /**
   * Presents the added course.
   *
   * @param outputData the saved course placement
   */
  void prepareSuccessView(AddCourseOutputData outputData);

  /**
   * Presents an add-course error.
   *
   * @param errorMessage the message to display
   */
  void prepareFailView(String errorMessage);

  /**
   * Presents a user's saved plan, replacing whatever was shown before.
   *
   * @param courses the saved entries in plan order
   */
  void preparePlanLoadedView(List<AddCourseOutputData> courses);
}
