package use_case.export_timetable_pdf;

import java.io.IOException;
import java.nio.file.Path;

public interface TimetablePdfGateway {
    byte[] render(TimetablePdfData timetable);

    Path save(Path destination, byte[] document) throws IOException;
}
