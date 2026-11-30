package use_case.delete_course;

/** Describes the entry removed from the course plan. */
public class DeleteCourseOutputData {
    private final int courseIndex;
    private final String courseId;

    /**
     * Creates a successful deletion result.
     *
     * @param courseIndex the entry's zero-based position before deletion
     * @param courseId the removed entry's course ID
     */
    public DeleteCourseOutputData(int courseIndex, String courseId) {
        this.courseIndex = courseIndex;
        this.courseId = courseId;
    }

    /** @return the entry's position before deletion */
    public int getCourseIndex() {
        return courseIndex;
    }

    /** @return the removed entry's course ID */
    public String getCourseId() {
        return courseId;
    }
}
