package use_case.export_timetable_pdf;

import entity.PlannedCourse;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

public interface TimetablePdfGateway {
    Path save(Path destination, List<PlannedCourse> plannedCourses) throws IOException;
}
