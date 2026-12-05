package view;

import entity.CourseSession;
import entity.CourseStatus;
import interface_adapter.course_plan.CoursePlanRow;
import interface_adapter.course_plan.CoursePlanState;
import interface_adapter.course_plan.CoursePlanViewModel;
import interface_adapter.course_plan.CoursePlanViewModelListener;
import interface_adapter.course_plan.ExportTimetablePdfController;
import interface_adapter.course_plan.SearchResultRow;
import interface_adapter.course_plan.add_course.AddCourseController;
import interface_adapter.course_plan.delete_course.DeleteCourseController;
import interface_adapter.course_plan.search_course.SearchCourseController;
import interface_adapter.course_plan.update_course_status.UpdateCourseStatusController;

import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.io.File;
import java.nio.file.Files;
import java.awt.event.MouseEvent;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutionException;

/**
 * Displays course search results and the student's timetable.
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
            new JTextField(16);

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

    private final CoursePlanGrid planGrid =
            new CoursePlanGrid(yearBox.getItemCount(), this::refreshPlanActionButtons);

    private final JLabel statusLabel =
            new JLabel(" ");

    private final DefaultListModel<SearchResultRow> resultsModel =
            new DefaultListModel<>();

    /** Shows each result's prerequisites when the mouse rests on it. */
    private final JList<SearchResultRow> resultsList = new JList<>(resultsModel) {
        @Override
        public String getToolTipText(MouseEvent event) {
            final int index = locationToIndex(event.getPoint());
            if (index < 0) {
                return null;
            }
            final String prerequisites = resultsModel.get(index).getPrerequisiteText();
            return prerequisites.isEmpty() ? "No prerequisites" : "Prerequisites: " + prerequisites;
        }
    };

    /** Course codes currently in the results list, to avoid rebuilding it on unrelated updates. */
    private List<String> shownResultIds = List.of();

    public CoursePlanView(CoursePlanViewModel viewModel, ExportTimetablePdfController exportController) {
        this.viewModel = viewModel;
        this.exportController = exportController;

        viewModel.addListener(this);

        buildLayout();

        addButton.setEnabled(false);
        updateStatusButton.setEnabled(false);
        deleteButton.setEnabled(false);
        updateStatusButton.addActionListener(event -> updateSelectedCourseStatus());

        resultsList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        resultsList.setToolTipText("");
        resultsList.addListSelectionListener(event -> {
            if (!event.getValueIsAdjusting()) {
                selectSearchResult();
            }
        });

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
        setPreferredSize(new Dimension(1120, 550));
        setBorder(
                BorderFactory.createEmptyBorder(
                        20, 20, 20, 20));

        final JPanel controls =
                new JPanel(new FlowLayout());

        controls.add(new JLabel("Search (code or title):"));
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
                new JScrollPane(planGrid),
                BorderLayout.CENTER);
        final JPanel planActions = new JPanel(new GridLayout(0, 1, 0, 5));
        planActions.add(updateStatusButton);
        planActions.add(deleteButton);

        final JButton exportButton = new JButton("Export as PDF");
        exportButton.addActionListener(event -> exportTimetable());
        planActions.add(exportButton);
        planPanel.add(planActions, BorderLayout.SOUTH);

        final JScrollPane resultsScroll = new JScrollPane(resultsList);
        resultsScroll.setBorder(BorderFactory.createTitledBorder("Search Results"));
        resultsScroll.setPreferredSize(new Dimension(300, 0));

        add(controls, BorderLayout.NORTH);
        add(resultsScroll, BorderLayout.WEST);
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

    /** Runs the search off the Swing thread, because it waits for the UofT calendar. */
    private void search() {
        final String query = courseIdField.getText();
        searchButton.setEnabled(false);
        statusLabel.setForeground(Color.DARK_GRAY);
        statusLabel.setText("Searching...");
        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() {
                searchCourseController.execute(query);
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException e) {
                    statusLabel.setForeground(Color.RED);
                    statusLabel.setText("Search failed.");
                } finally {
                    searchButton.setEnabled(true);
                }
            }
        }.execute();
    }

    /** Makes the clicked search result the course that "Add Course" will add. */
    private void selectSearchResult() {
        final SearchResultRow selected = resultsList.getSelectedValue();
        if (selected == null) {
            return;
        }
        viewModel.getState().setSelectedCourseId(selected.getCourseId());
        showSelectedCourse(selected.getCourseId());
    }

    private void showSelectedCourse(String courseId) {
        if (courseId.isEmpty()) {
            selectedCourseLabel.setText("No course selected");
            addButton.setEnabled(false);
        }
        else {
            selectedCourseLabel.setText("Selected: " + courseId);
            addButton.setEnabled(true);
        }
    }

    /** Rebuilds the results list only when a new search changed it. */
    private void showSearchResults(List<SearchResultRow> results) {
        final List<String> ids = new ArrayList<>();
        for (SearchResultRow row : results) {
            ids.add(row.getCourseId());
        }
        if (ids.equals(shownResultIds)) {
            return;
        }
        shownResultIds = ids;
        resultsModel.clear();
        for (SearchResultRow row : results) {
            resultsModel.addElement(row);
        }
        if (results.size() == 1) {
            resultsList.setSelectedIndex(0);
        }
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
    
    /** Toggles the selected timetable entry using its original plan index. */
    private void updateSelectedCourseStatus() {
        final CoursePlanRow selected = planGrid.getSelectedCourse();
        if (selected != null && updateCourseStatusController != null) {
            updateCourseStatusController.execute(planGrid.getSelectedIndex(), nextStatus(selected));
        }
    }

    private void refreshPlanActionButtons() {
        final CoursePlanRow selected = planGrid.getSelectedCourse();
        updateStatusButton.setEnabled(selected != null && updateCourseStatusController != null);
        deleteButton.setEnabled(selected != null && deleteCourseController != null);
        updateStatusButton.setText(selected != null && nextStatus(selected) == CourseStatus.PLANNED
                ? "Mark Planned" : "Mark Completed");
    }

    private static CourseStatus nextStatus(CoursePlanRow row) {
        return row.getStatus() == CourseStatus.PLANNED ? CourseStatus.COMPLETED : CourseStatus.PLANNED;
    }

    /** Uses the selected course's original position in the shared plan. */
    private void deleteSelectedCourse() {
        final int selectedIndex = planGrid.getSelectedIndex();
        if (selectedIndex >= 0 && deleteCourseController != null) {
            deleteCourseController.execute(selectedIndex);
        }
    }

    /**
     * Refreshes the timetable, search selection, and status message from the view model.
     */
    @Override
    public void stateChanged() {
        // Search results arrive from a background thread; Swing must be updated on its own thread.
        if (!SwingUtilities.isEventDispatchThread()) {
            SwingUtilities.invokeLater(this::stateChanged);
            return;
        }
        final CoursePlanState state =
                viewModel.getState();

        planGrid.setCourses(state.getPlannedCourses());
        refreshPlanActionButtons();
        showSearchResults(state.getSearchResults());
        showSelectedCourse(state.getSelectedCourseId());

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
