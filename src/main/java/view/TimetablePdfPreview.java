package view;

import javax.swing.JOptionPane;
import java.awt.Component;
import java.awt.Desktop;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

final class TimetablePdfPreview {
    private TimetablePdfPreview() {
    }

    static boolean confirmExport(Component parent, byte[] document) {
        final String message;
        if (open(document)) {
            message = "Review the timetable in your PDF viewer, then return here to save it.";
        }
        else {
            message = "The PDF viewer could not open the preview. You can still save the PDF.";
        }

        final Object[] options = {"Save PDF…", "Cancel"};
        return JOptionPane.showOptionDialog(parent, message, "Timetable PDF Preview",
                JOptionPane.DEFAULT_OPTION, JOptionPane.INFORMATION_MESSAGE,
                null, options, options[1]) == 0;
    }

    private static boolean open(byte[] document) {
        try {
            if (!Desktop.isDesktopSupported() || !Desktop.getDesktop().isSupported(Desktop.Action.OPEN)) {
                return false;
            }
            final Path preview = Files.createTempFile("timetable-preview-", ".pdf");
            // Keep the document available while the external viewer is using it.
            preview.toFile().deleteOnExit();
            Files.write(preview, document);
            Desktop.getDesktop().open(preview.toFile());
            return true;
        }
        catch (IOException | UnsupportedOperationException | SecurityException exception) {
            return false;
        }
    }
}
