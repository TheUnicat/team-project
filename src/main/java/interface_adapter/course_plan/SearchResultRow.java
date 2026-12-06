package interface_adapter.course_plan;

/**
 * One course in the search results list, ready to display.
 */
public class SearchResultRow {
    private final String courseId;
    private final String title;
    private final String prerequisiteText;

    /**
     * Creates a search result row.
     *
     * @param courseId the course code, such as {@code CSC148H1}
     * @param title the course title
     * @param prerequisiteText the prerequisite sentence, empty if none
     */
    public SearchResultRow(String courseId, String title, String prerequisiteText) {
        this.courseId = courseId;
        this.title = title;
        this.prerequisiteText = prerequisiteText;
    }

    public String getCourseId() {
        return courseId;
    }

    public String getTitle() {
        return title;
    }

    public String getPrerequisiteText() {
        return prerequisiteText;
    }

    /** The text shown in the list, e.g. "CSC148H1  Introduction to Computer Science". */
    @Override
    public String toString() {
        return title.isEmpty() ? courseId : courseId + "  " + title;
    }
}
