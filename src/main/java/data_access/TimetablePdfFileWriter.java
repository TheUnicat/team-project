package data_access;

import use_case.export_timetable_pdf.TimetablePdfData;
import use_case.export_timetable_pdf.TimetablePdfData.CourseRow;
import use_case.export_timetable_pdf.TimetablePdfGateway;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.Charset;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class TimetablePdfFileWriter implements TimetablePdfGateway {
    private static final Charset PDF_TEXT_ENCODING = Charset.forName("windows-1252");
    private static final int COURSES_PER_PAGE = 21;

    private static final String INK = "0.10 0.16 0.25";
    private static final String MUTED = "0.31 0.38 0.47";
    private static final String WHITE = "1 1 1";
    private static final int ROW_HEIGHT = 27;

    @Override
    public Path save(Path destination, TimetablePdfData timetable) throws IOException {
        final byte[] document = createPdf(timetable);
        final Path target = destination.toAbsolutePath();
        final Path temporary = Files.createTempFile(target.getParent(), ".timetable-", ".pdf");
        try {
            Files.write(temporary, document);
            Files.move(temporary, target, StandardCopyOption.REPLACE_EXISTING);
        }
        finally {
            Files.deleteIfExists(temporary);
        }
        return target;
    }

    private byte[] createPdf(TimetablePdfData timetable) {
        final List<CourseRow> courses = timetable.getRows();
        final ByteArrayOutputStream pdf = new ByteArrayOutputStream();
        final List<Integer> offsets = new ArrayList<>();
        final int pageCount = Math.max(1, (courses.size() + COURSES_PER_PAGE - 1) / COURSES_PER_PAGE);
        final StringBuilder pageReferences = new StringBuilder();

        // The catalog, page tree, and two shared fonts occupy objects 1 through 4.
        for (int page = 0; page < pageCount; page++) {
            pageReferences.append(5 + 2 * page).append(" 0 R ");
        }

        write(pdf, "%PDF-1.4\n");
        writeObject(pdf, offsets, "<< /Type /Catalog /Pages 2 0 R >>");
        writeObject(pdf, offsets, "<< /Type /Pages /Count " + pageCount
                + " /Kids [" + pageReferences + "] >>");
        writeObject(pdf, offsets, "<< /Type /Font /Subtype /Type1"
                + " /BaseFont /Helvetica /Encoding /WinAnsiEncoding >>");

        writeObject(pdf, offsets, "<< /Type /Font /Subtype /Type1"
                + " /BaseFont /Helvetica-Bold /Encoding /WinAnsiEncoding >>");

        for (int page = 0; page < pageCount; page++) {
            final int contentObject = 6 + 2 * page;
            writeObject(pdf, offsets, "<< /Type /Page /Parent 2 0 R /MediaBox [0 0 612 792]"
                    + " /Resources << /Font << /F1 3 0 R /F2 4 0 R >> >>"
                    + " /Contents " + contentObject + " 0 R >>");

            final int firstCourse = page * COURSES_PER_PAGE;
            final int end = Math.min(firstCourse + COURSES_PER_PAGE, courses.size());
            final String content = pageContent(courses.subList(firstCourse, end),
                    timetable, page + 1, pageCount);
            writeObject(pdf, offsets, "<< /Length " + content.getBytes(PDF_TEXT_ENCODING).length
                    + " >>\nstream\n" + content + "endstream");
        }

        final int crossReferenceOffset = pdf.size();
        write(pdf, "xref\n0 " + (offsets.size() + 1) + "\n0000000000 65535 f \n");
        for (int offset : offsets) {
            write(pdf, String.format(Locale.ROOT, "%010d 00000 n \n", offset));
        }
        write(pdf, "trailer\n<< /Size " + (offsets.size() + 1)
                + " /Root 1 0 R >>\nstartxref\n" + crossReferenceOffset + "\n%%EOF\n");
        return pdf.toByteArray();
    }

    private String pageContent(List<CourseRow> courses, TimetablePdfData timetable, int page, int pageCount) {
        final StringBuilder content = new StringBuilder();
        rectangle(content, 42, 675, 528, 80, INK);
        drawText(content, 60, 719, "F2", 24, WHITE, "Course Timetable");
        drawText(content, 60, 693, "F1", 11, WHITE,
                timetable.getRows().size() + " total   /   " + timetable.getPlannedCount() + " planned   /   "
                        + timetable.getCompletedCount() + " completed");

        rectangle(content, 42, 626, 528, 29, "0.89 0.93 0.97");
        drawText(content, 56, 637, "F2", 10, INK, "Course");
        drawText(content, 170, 637, "F2", 10, INK, "Study year");
        drawText(content, 277, 637, "F2", 10, INK, "Session");
        drawText(content, 447, 637, "F2", 10, INK, "Status");

        if (courses.isEmpty()) {
            drawText(content, 56, 606, "F1", 11, MUTED, "No courses planned.");
        }
        for (int index = 0; index < courses.size(); index++) {
            final CourseRow course = courses.get(index);
            final int bottom = 626 - (index + 1) * ROW_HEIGHT;
            final boolean isCompleted = course.isCompleted();
            rectangle(content, 42, bottom, 528, ROW_HEIGHT, index % 2 == 0 ? WHITE : "0.96 0.97 0.99");
            drawText(content, 56, bottom + 9, "F2", 11, INK, course.getCourseId());
            drawText(content, 170, bottom + 9, "F1", 11, INK, "Year " + course.getStudyYear());
            drawText(content, 277, bottom + 9, "F1", 11, INK, course.getSession());
            rectangle(content, 447, bottom + 5, 88, 17,
                    isCompleted ? "0.86 0.95 0.89" : "0.89 0.93 0.99");
            drawText(content, 455, bottom + 10, "F2", 9,
                    isCompleted ? "0.12 0.34 0.23" : "0.14 0.29 0.51",
                    isCompleted ? "Completed" : "Planned");
        }

        rectangle(content, 42, 47, 528, 1, "0.84 0.88 0.92");
        drawText(content, 42, 30, "F1", 9, MUTED, "Page " + page + " of " + pageCount);
        return content.toString();
    }

    private void rectangle(StringBuilder content, int x, int y, int width, int height, String color) {
        content.append(color).append(" rg ").append(x).append(' ').append(y).append(' ')
                .append(width).append(' ').append(height).append(" re f\n");
    }

    private void drawText(StringBuilder content, int x, int y, String font, int size, String color, String value) {
        final String escaped = value.replace("\\", "\\\\")
                .replace("(", "\\(").replace(")", "\\)")
                .replace('\n', ' ').replace('\r', ' ');
        content.append("BT /").append(font).append(' ').append(size).append(" Tf ")
                .append(color).append(" rg ").append(x).append(' ').append(y)
                .append(" Td (").append(escaped).append(") Tj ET\n");
    }

    private void writeObject(ByteArrayOutputStream pdf, List<Integer> offsets, String body) {
        offsets.add(pdf.size());
        write(pdf, offsets.size() + " 0 obj\n" + body + "\nendobj\n");
    }

    private void write(ByteArrayOutputStream pdf, String value) {
        pdf.writeBytes(value.getBytes(PDF_TEXT_ENCODING));
    }
}
