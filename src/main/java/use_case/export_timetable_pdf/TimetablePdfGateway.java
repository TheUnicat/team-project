package use_case.export_timetable_pdf;

import java.io.IOException;
import java.nio.file.Path;

public interface TimetablePdfGateway {
    Path save(Path destination, TimetablePdfData timetable) throws IOException;
}
