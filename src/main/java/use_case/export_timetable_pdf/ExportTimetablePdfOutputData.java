package use_case.export_timetable_pdf;

import java.nio.file.Path;

public final class ExportTimetablePdfOutputData {
    private final Path savedPath;

    public ExportTimetablePdfOutputData(Path savedPath) {
        this.savedPath = savedPath;
    }

    public Path getSavedPath() {
        return savedPath;
    }
}
