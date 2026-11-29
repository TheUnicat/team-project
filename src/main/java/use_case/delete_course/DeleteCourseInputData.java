package use_case.delete_course;

/** Identifies a planned course by its zero-based position in the plan. */
public class DeleteCourseInputData {
    private final int courseIndex;

    /**
     * Creates a request to delete a planned course.
     *
     * @param courseIndex the entry's zero-based position
     */
    public DeleteCourseInputData(int courseIndex) {
        this.courseIndex = courseIndex;
    }

    /** @return the entry's zero-based position */
    public int getCourseIndex() {
        return courseIndex;
    }
}
