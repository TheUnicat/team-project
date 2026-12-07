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

    static void showPreview(Component parent, byte[] document) {
        if (!open(document)) {
            JOptionPane.showMessageDialog(parent, "The PDF viewer could not open the preview.",
                    "Timetable PDF Preview", JOptionPane.WARNING_MESSAGE);
        }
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
