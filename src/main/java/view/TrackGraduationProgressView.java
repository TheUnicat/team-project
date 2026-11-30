package view;

import interface_adapter.track_graduation_progress.TrackGraduationProgressController;
import interface_adapter.track_graduation_progress.TrackGraduationProgressViewModel;

import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import java.util.List;

/**
 * Displays the Computer Science Major's Year 2 requirement statuses.
 */
public class TrackGraduationProgressView extends JPanel {

    public TrackGraduationProgressView(
            TrackGraduationProgressController controller,
            TrackGraduationProgressViewModel viewModel,
            String degreeId,
            String programId) {
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));

        JTextArea requirementsArea = new JTextArea(8, 30);
        requirementsArea.setEditable(false);
        requirementsArea.setLineWrap(true);
        requirementsArea.setWrapStyleWord(true);

        List<String> initialRows = viewModel.getRequirementRows();
        requirementsArea.setText(initialRows.isEmpty()
                ? "Not checked"
                : String.join("\n", initialRows));

        viewModel.addRequirementRowsChangeListener(event ->
                requirementsArea.setText(String.join("\n", viewModel.getRequirementRows())));

        JButton checkButton = new JButton("Check Progress");
        checkButton.addActionListener(event ->
                controller.checkProgress(degreeId, List.of(programId)));

        add(new JLabel("Computer Science Major — Year 2 Requirements"));
        add(new JScrollPane(requirementsArea));
        add(checkButton);
    }
}