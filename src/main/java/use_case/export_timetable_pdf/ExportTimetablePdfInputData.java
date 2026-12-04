package use_case.export_timetable_pdf;

import java.nio.file.Path;

public final class ExportTimetablePdfInputData {
    private final Path destination;

    private final byte[] document;

    public ExportTimetablePdfInputData(Path destination, byte[] document) {
        this.destination = destination;
        this.document = document.clone();
    }

    public byte[] getDocument() {
        return document.clone();
    }

    public Path getDestination() {
        return destination;
    }
}
