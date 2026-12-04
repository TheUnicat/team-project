package view;

import interface_adapter.track_graduation_progress.TrackGraduationProgressController;
import interface_adapter.track_graduation_progress.TrackGraduationProgressViewModel;

import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextPane;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import javax.swing.text.SimpleAttributeSet;
import javax.swing.text.StyleConstants;
import javax.swing.text.StyledDocument;
import java.awt.Dimension;
import java.util.List;
import java.util.concurrent.ExecutionException;

/**
 * Displays the Computer Science Major's requirement statuses by section.
 */
public class TrackGraduationProgressView extends JPanel {

    public TrackGraduationProgressView(
            TrackGraduationProgressController controller,
            TrackGraduationProgressViewModel viewModel,
            String degreeId,
            String programId) {
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));

        JTextPane requirementsArea = new JTextPane();
        requirementsArea.setEditable(false);
        renderRows(requirementsArea, viewModel.getRequirementRows());

        viewModel.addRequirementRowsChangeListener(event -> {
            List<String> rows = viewModel.getRequirementRows();
            SwingUtilities.invokeLater(() -> renderRows(requirementsArea, rows));
        });

        JButton checkButton = new JButton("Check Progress");
        checkButton.addActionListener(event -> {
            checkButton.setEnabled(false);
            new SwingWorker<Void, Void>() {
                @Override
                protected Void doInBackground() {
                    controller.checkProgress(degreeId, List.of(programId));
                    return null;
                }

                @Override
                protected void done() {
                    try {
                        get();
                        renderRows(requirementsArea, viewModel.getRequirementRows());
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        requirementsArea.setText("Progress check interrupted");
                    } catch (ExecutionException e) {
                        requirementsArea.setText("Could not check progress");
                    } finally {
                        checkButton.setEnabled(true);
                    }
                }
            }.execute();
        });

        add(new JLabel("Computer Science Major — Completion Requirements"));
        JScrollPane scrollPane = new JScrollPane(requirementsArea);
        scrollPane.setPreferredSize(new Dimension(360, 160));
        add(scrollPane);
        add(checkButton);
    }

    private static void renderRows(JTextPane pane, List<String> rows) {
        pane.setText(rows.isEmpty() ? "Not checked" : String.join("\n", rows));
        StyledDocument document = pane.getStyledDocument();
        SimpleAttributeSet regular = new SimpleAttributeSet();
        StyleConstants.setBold(regular, false);
        document.setCharacterAttributes(0, document.getLength(), regular, false);

        SimpleAttributeSet bold = new SimpleAttributeSet();
        StyleConstants.setBold(bold, true);

        int offset = 0;
        for (String row : rows) {
            int statusStart = row.lastIndexOf(" — ");
            if (statusStart >= 0) {
                int valueStart = statusStart + " — ".length();
                document.setCharacterAttributes(offset + valueStart, row.length() - valueStart, bold, false);
            }
            offset += row.length() + 1;
        }
        pane.setCaretPosition(0);
    }
}
