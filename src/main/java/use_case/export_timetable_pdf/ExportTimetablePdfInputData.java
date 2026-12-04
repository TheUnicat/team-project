package use_case.export_timetable_pdf;

import java.nio.file.Path;

public final class ExportTimetablePdfInputData {
    private final Path destination;

    public ExportTimetablePdfInputData(Path destination) {
        this.destination = destination;
    }

    public Path getDestination() {
        return destination;
    }
}
