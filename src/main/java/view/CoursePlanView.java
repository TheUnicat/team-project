package view;

import entity.CourseSession;
import entity.CourseStatus;
import interface_adapter.course_plan.CoursePlanRow;
import interface_adapter.course_plan.CoursePlanState;
import interface_adapter.course_plan.CoursePlanViewModel;
import interface_adapter.course_plan.CoursePlanViewModelListener;
import interface_adapter.course_plan.ExportTimetablePdfController;
import interface_adapter.course_plan.add_course.AddCourseController;
import interface_adapter.course_plan.delete_course.DeleteCourseController;
import interface_adapter.course_plan.search_course.SearchCourseController;
import interface_adapter.course_plan.update_course_status.UpdateCourseStatusController;

import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;

/**
 * Displays course search results and the student's planned courses.
 */
public class CoursePlanView extends JPanel
        implements CoursePlanViewModelListener {

    private static final Color SUCCESS_COLOR =
            new Color(0, 128, 0);

    private final CoursePlanViewModel viewModel;
    private final ExportTimetablePdfController exportController;
    private AddCourseController addCourseController;
    private DeleteCourseController deleteCourseController;
    private SearchCourseController searchCourseController;
    private UpdateCourseStatusController updateCourseStatusController;

    private final JTextField courseIdField =
            new JTextField(10);

    private final JButton searchButton =
            new JButton("Search");

    private final JLabel selectedCourseLabel =
            new JLabel("No course selected");

    private final JComboBox<Integer> yearBox =
            new JComboBox<>(new Integer[]{
                    1, 2, 3, 4, 5
            });

    private final JComboBox<CourseSession> sessionBox =
            new JComboBox<>(CourseSession.values());

    private final JButton addButton =
            new JButton("Add Course");

    private final JButton updateStatusButton = new JButton("Mark Completed");
    private final JButton deleteButton =
            new JButton("Delete Selected Course");

    private final DefaultListModel<CoursePlanRow> planListModel =
            new DefaultListModel<>();

    private final JList<CoursePlanRow> planList =
            new JList<>(planListModel);

    private final JLabel statusLabel =
            new JLabel(" ");

    public CoursePlanView(CoursePlanViewModel viewModel, ExportTimetablePdfController exportController) {
        this.viewModel = viewModel;
        this.exportController = exportController;

        viewModel.addListener(this);

        buildLayout();

        addButton.setEnabled(false);
        updateStatusButton.setEnabled(false);
        deleteButton.setEnabled(false);
        planList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        planList.addListSelectionListener(event -> refreshPlanActionButtons());
        updateStatusButton.addActionListener(event -> updateSelectedCourseStatus());

        searchButton.addActionListener(
                event -> search());
        courseIdField.addActionListener(
                event -> search());
        addButton.addActionListener(
                event -> submit());
        deleteButton.addActionListener(
                event -> deleteSelectedCourse());
    }

    private void buildLayout() {
        setLayout(new BorderLayout(10, 10));
        setPreferredSize(new Dimension(850, 500));
        setBorder(
                BorderFactory.createEmptyBorder(
                        20, 20, 20, 20));

        final JPanel controls =
                new JPanel(new FlowLayout());

        controls.add(new JLabel("Course ID:"));
        controls.add(courseIdField);
        controls.add(searchButton);
        controls.add(selectedCourseLabel);

        controls.add(new JLabel("Year:"));
        controls.add(yearBox);

        controls.add(new JLabel("Session:"));
        controls.add(sessionBox);

        controls.add(addButton);

        final JPanel planPanel =
                new JPanel(new BorderLayout());

        planPanel.setBorder(
                BorderFactory.createTitledBorder(
                        "Course Plan"));

        planPanel.add(
                new JScrollPane(planList),
                BorderLayout.CENTER);
        final JPanel planActions = new JPanel(new FlowLayout(FlowLayout.LEADING));
        planActions.add(updateStatusButton);
        planActions.add(deleteButton);
        planPanel.add(planActions, BorderLayout.SOUTH);

        final JButton exportButton = new JButton("Export as PDF");
        exportButton.addActionListener(event -> exportTimetable());
        final JPanel planActions = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        planActions.add(exportButton);
        planPanel.add(planActions, BorderLayout.SOUTH);

        add(controls, BorderLayout.NORTH);
        add(planPanel, BorderLayout.CENTER);
        add(statusLabel, BorderLayout.SOUTH);
    }

    /**
     * Submits the course from the latest successful search with the selected year and session.
     */
    private void submit() {
        final String courseId =
                viewModel.getState().getSelectedCourseId();

        final int studyYear =
                (Integer) yearBox.getSelectedItem();

        final CourseSession session =
                (CourseSession) sessionBox.getSelectedItem();

        addCourseController.execute(
                courseId,
                studyYear,
                session);
    }

    private void search() {
        searchCourseController.execute(
                courseIdField.getText());
    }

    private void exportTimetable() {
        final JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Export Timetable as PDF");
        chooser.setFileFilter(new FileNameExtensionFilter("PDF files", "pdf"));
        chooser.setSelectedFile(new File("timetable.pdf"));
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }

        final Path selected = chooser.getSelectedFile().toPath();
        final String fileName = selected.getFileName().toString();
        final Path destination = fileName.toLowerCase(Locale.ROOT).endsWith(".pdf")
                ? selected : selected.resolveSibling(fileName + ".pdf");

        if (Files.isRegularFile(destination) && JOptionPane.showConfirmDialog(
                this, "Replace " + destination.getFileName() + "?",
                "Confirm Replacement", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) {
            return;
        }

        exportController.execute(destination);
    }

    /** Uses the selected row's position in the plan's display order. */
    private void deleteSelectedCourse() {
        deleteCourseController.execute(planList.getSelectedIndex());
        
    }
    
    private void updateSelectedCourseStatus() {
        final CoursePlanRow selected = planList.getSelectedValue();
        if (selected != null && updateCourseStatusController != null) {
            updateCourseStatusController.execute(planList.getSelectedIndex(), nextStatus(selected));
    }

    private void refreshPlanActionButtons() {
        final CoursePlanRow selected = planList.getSelectedValue();
        updateStatusButton.setEnabled(selected != null && updateCourseStatusController != null);
        deleteButton.setEnabled(selected != null && deleteCourseController != null);
        updateStatusButton.setText(selected != null && nextStatus(selected) == CourseStatus.PLANNED
                ? "Mark Planned" : "Mark Completed");
    }

    private static CourseStatus nextStatus(CoursePlanRow row) {
        return row.getStatus() == CourseStatus.PLANNED ? CourseStatus.COMPLETED : CourseStatus.PLANNED;
    }

    /** Uses the selected row's position in the plan's display order. */
    private void deleteSelectedCourse() {
        final int selectedIndex = planList.getSelectedIndex();
        if (selectedIndex >= 0 && deleteCourseController != null) {
            deleteCourseController.execute(selectedIndex);
        }
    }

    /**
     * Refreshes the plan list, selected course, and status message from the view model.
     */
    @Override
    public void stateChanged() {
        final CoursePlanState state =
                viewModel.getState();

        final int selectedIndex = planList.getSelectedIndex();
        final int previousSize = planListModel.size();
        planListModel.clear();
        planListModel.addAll(state.getPlannedCourses());
        // After a deletion, the old index may now point to a different course.
        if (selectedIndex >= 0 && planListModel.size() >= previousSize) {
            planList.setSelectedIndex(selectedIndex);
        }
        refreshPlanActionButtons();

        final String selectedCourseId =
                state.getSelectedCourseId();

        if (selectedCourseId.isEmpty()) {
            selectedCourseLabel.setText(
                    "No course selected");
            addButton.setEnabled(false);
        }
        else {
            selectedCourseLabel.setText(
                    "Selected: " + selectedCourseId);
            addButton.setEnabled(true);
        }

        if (!state.getErrorMessage().isEmpty()) {
            statusLabel.setForeground(Color.RED);
            statusLabel.setText(
                    state.getErrorMessage());
        }
        else {
            statusLabel.setForeground(SUCCESS_COLOR);
            statusLabel.setText(
                    state.getSuccessMessage());
        }
    }

    public void setAddCourseController(
            AddCourseController addCourseController) {
        this.addCourseController = addCourseController;
    }
    /**
     * Adds the graduation progress view beside the course plan.
     *
     * @param progressView the graduation progress view to display
     */
    public void setGraduationProgressView(TrackGraduationProgressView progressView) {
        add(progressView, BorderLayout.EAST);
    }

    public void setSearchCourseController(
            SearchCourseController searchCourseController) {
        this.searchCourseController = searchCourseController;
    }

    public void setUpdateCourseStatusController(UpdateCourseStatusController updateCourseStatusController) {
        this.updateCourseStatusController = updateCourseStatusController;
        refreshPlanActionButtons();
    }

    public void setDeleteCourseController(DeleteCourseController deleteCourseController) {
        this.deleteCourseController = deleteCourseController;
        refreshPlanActionButtons();
    }
}
