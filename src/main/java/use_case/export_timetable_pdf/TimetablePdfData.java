package use_case.export_timetable_pdf;

import java.util.List;

/** Course rows and status totals for a single export. */
public final class TimetablePdfData {
    private final List<CourseRow> rows;
    private final int completedCount;

    public TimetablePdfData(List<CourseRow> rows, int completedCount) {
        this.rows = List.copyOf(rows);
        this.completedCount = completedCount;
    }

    public List<CourseRow> getRows() {
        return rows;
    }

    public int getPlannedCount() {
        return rows.size() - completedCount;
    }

    public int getCompletedCount() {
        return completedCount;
    }

    public static final class CourseRow {
        private final String courseId;
        private final int studyYear;
        private final String session;
        private final boolean completed;

        public CourseRow(String courseId, int studyYear, String session, boolean completed) {
            this.courseId = courseId;
            this.studyYear = studyYear;
            this.session = session;
            this.completed = completed;
        }

        public String getCourseId() {
            return courseId;
        }

        public int getStudyYear() {
            return studyYear;
        }

        public String getSession() {
            return session;
        }

        public boolean isCompleted() {
            return completed;
        }
    }
}
