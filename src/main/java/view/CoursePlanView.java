package view;

import entity.CourseSession;
import entity.CourseStatus;
import interface_adapter.course_plan.CoursePlanRow;
import interface_adapter.course_plan.CoursePlanState;
import interface_adapter.course_plan.CoursePlanViewModel;
import interface_adapter.course_plan.CoursePlanViewModelListener;
import interface_adapter.course_plan.SearchResultRow;
import interface_adapter.course_plan.export_timetable_pdf.ExportTimetablePdfController;
import interface_adapter.course_plan.add_course.AddCourseController;
import interface_adapter.course_plan.delete_course.DeleteCourseController;
import interface_adapter.course_plan.search_course.SearchCourseController;
import interface_adapter.course_plan.update_course_status.UpdateCourseStatusController;

import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.awt.datatransfer.StringSelection;
import java.awt.datatransfer.Transferable;
import java.awt.event.MouseEvent;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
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
            new JTextField(10);

    private final JButton searchButton =
            new JButton("Search");

    private final JComboBox<String> courseResults = new JComboBox<>();
    private List<String> displayedCourseIds = List.of();
    private boolean searching;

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

    /** The search results with titles; each one can be dragged onto the timetable. */
    private final JList<SearchResultRow> resultsList = new JList<>(resultsModel) {
        @Override
        public String getToolTipText(MouseEvent event) {
            final int index = locationToIndex(event.getPoint());
            if (index < 0) {
                return null;
            }
            final SearchResultRow row = resultsModel.get(index);
            final String prerequisites = row.getPrerequisiteText();
            final String courseId = row.getCourseId().toUpperCase(Locale.ROOT);
            final List<String> requiring = viewModel.getState().getRequiredFor().get(courseId);
            if (requiring == null) {
                // Looked up the first time the mouse rests on the course; shown on the next hover.
                loadRequiredFor(List.of(courseId));
            }
            return (prerequisites.isEmpty() ? "No prerequisites listed" : "Prerequisites: " + prerequisites)
                    + " — " + (requiring == null ? "Required for: loading…" : CoursePlanGrid.requiredForText(requiring));
        }
    };
    private List<SearchResultRow> displayedResults = List.of();

    /** Planned course codes whose prerequisites were already requested from the catalog. */
    private final Set<String> requestedPrerequisites = new HashSet<>();

    /** Course codes whose "required for" list was already requested from the catalog. */
    private final Set<String> requestedRequiredFor = new HashSet<>();

    public CoursePlanView(CoursePlanViewModel viewModel, ExportTimetablePdfController exportController) {
        this.viewModel = viewModel;
        this.exportController = exportController;

        viewModel.addListener(this);

        buildLayout();

        addButton.setEnabled(false);
        courseIdField.setToolTipText("Enter a course code, a prefix such as CSC207, or title words such as calculus.");
        courseResults.setEnabled(false);
        courseResults.setPrototypeDisplayValue("CSC207H1");
        courseResults.getAccessibleContext().setAccessibleName("Matching courses");
        courseResults.addActionListener(event -> refreshAddButton());
        updateStatusButton.setEnabled(false);
        deleteButton.setEnabled(false);
        updateStatusButton.addActionListener(event -> updateSelectedCourseStatus());

        resultsList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        resultsList.getAccessibleContext().setAccessibleName("Search results");
        resultsList.setToolTipText("");
        // Swing rejects drag support when no display is attached, as in the automated tests.
        if (!GraphicsEnvironment.isHeadless()) {
            resultsList.setDragEnabled(true);
        }
        resultsList.setTransferHandler(new CourseDragHandler());
        resultsList.addListSelectionListener(event -> {
            // Keep the drop-down in step, so "Add Course" adds the course picked in the list.
            if (!event.getValueIsAdjusting() && resultsList.getSelectedIndex() >= 0
                    && resultsList.getSelectedIndex() < courseResults.getItemCount()) {
                courseResults.setSelectedIndex(resultsList.getSelectedIndex());
            }
        });
        planGrid.setCourseDropListener(this::addDroppedCourse);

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

        controls.add(new JLabel("Course code or title:"));
        controls.add(courseIdField);
        controls.add(searchButton);
        controls.add(new JLabel("Matches:"));
        controls.add(courseResults);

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
        resultsScroll.setBorder(BorderFactory.createTitledBorder("Search Results (drag onto the timetable)"));
        resultsScroll.setPreferredSize(new Dimension(280, 0));

        add(controls, BorderLayout.NORTH);
        add(resultsScroll, BorderLayout.WEST);
        add(planPanel, BorderLayout.CENTER);
        add(statusLabel, BorderLayout.SOUTH);
    }

    /**
     * Adds the selected search result using its official code and the chosen year and session.
     */
    private void submit() {
        final String courseId = (String) courseResults.getSelectedItem();
        if (searching || courseId == null || addCourseController == null) {
            return;
        }

        final int studyYear =
                (Integer) yearBox.getSelectedItem();

        final CourseSession session =
                (CourseSession) sessionBox.getSelectedItem();

        addCourseController.execute(
                courseId,
                studyYear,
                session);
    }

    /**
     * Asks the catalog, off the Swing thread, for the prerequisites of planned courses that
     * have none yet (for example a plan loaded at login). Each course is asked for once.
     */
    private void loadMissingPrerequisites(CoursePlanState state) {
        if (searchCourseController == null) {
            return;
        }
        final Map<String, String> known = state.getPrerequisites();
        final List<String> missing = new ArrayList<>();
        for (CoursePlanRow course : state.getPlannedCourses()) {
            final String courseId = course.getCourseId().toUpperCase(Locale.ROOT);
            if (!known.containsKey(courseId) && requestedPrerequisites.add(courseId)) {
                missing.add(courseId);
            }
        }
        final List<String> planned = new ArrayList<>();
        for (CoursePlanRow course : state.getPlannedCourses()) {
            planned.add(course.getCourseId().toUpperCase(Locale.ROOT));
        }
        loadRequiredFor(planned);
        if (missing.isEmpty()) {
            return;
        }
        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() {
                searchCourseController.loadPrerequisites(missing);
                return null;
            }
        }.execute();
    }

    /**
     * Asks the catalog, off the Swing thread, which courses require the given courses.
     * Each course is asked for once.
     */
    private void loadRequiredFor(List<String> courseIds) {
        if (searchCourseController == null) {
            return;
        }
        final List<String> missing = new ArrayList<>();
        for (String courseId : courseIds) {
            if (requestedRequiredFor.add(courseId)) {
                missing.add(courseId);
            }
        }
        if (missing.isEmpty()) {
            return;
        }
        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() {
                searchCourseController.loadRequiredFor(missing);
                return null;
            }
        }.execute();
    }

    /** Adds a course dragged from the search results onto a timetable cell. */
    private void addDroppedCourse(String courseId, int studyYear, CourseSession session) {
        if (!searching && addCourseController != null) {
            addCourseController.execute(courseId, studyYear, session);
        }
    }

    /** Lets a search result be dragged as its course code. */
    private final class CourseDragHandler extends TransferHandler {
        @Override
        public int getSourceActions(JComponent component) {
            return COPY;
        }

        @Override
        protected Transferable createTransferable(JComponent component) {
            final SearchResultRow selected = resultsList.getSelectedValue();
            return selected == null ? null : new StringSelection(selected.getCourseId());
        }
    }

    /**
     * Runs the catalog lookup off the Swing event thread and prevents adding a stale result.
     * A single match is selected automatically once the search finishes.
     */
    private void search() {
        if (searching || searchCourseController == null) {
            return;
        }
        final String query = courseIdField.getText();
        searching = true;
        courseResults.setSelectedIndex(-1);
        searchButton.setEnabled(false);
        refreshAddButton();
        statusLabel.setForeground(UIManager.getColor("Label.foreground"));
        statusLabel.setText("Searching for courses…");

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
                } catch (InterruptedException exception) {
                    Thread.currentThread().interrupt();
                    showSearchFailure();
                } catch (ExecutionException exception) {
                    showSearchFailure();
                } finally {
                    searching = false;
                    searchButton.setEnabled(true);
                    courseResults.setSelectedIndex(displayedCourseIds.size() == 1 ? 0 : -1);
                    refreshAddButton();
                }
            }
        }.execute();
    }

    private void showSearchFailure() {
        final CoursePlanState state = viewModel.getState();
        state.setMatchingCourseIds(List.of());
        state.setSearchResults(List.of());
        state.setSuccessMessage("");
        state.setErrorMessage("Unable to search the course catalog. Please try again.");
        viewModel.notifyStateChanged();
    }

    private void refreshAddButton() {
        courseResults.setEnabled(!searching && !displayedCourseIds.isEmpty());
        addButton.setEnabled(!searching && addCourseController != null && courseResults.getSelectedIndex() >= 0);
    }

    private void exportTimetable() {
        final JComboBox<String> scope = new JComboBox<>();
        final JComboBox<String> year = new JComboBox<>();
        year.addItem("All years");
        for (int i = 0; i < yearBox.getItemCount(); i++) {
            year.addItem("Year " + yearBox.getItemAt(i));
        }
        final JComboBox<String> session = new JComboBox<>();
        session.addItem("All sessions");
        for (CourseSession value : CourseSession.values()) {
            session.addItem(value.toString());
        }

        final JPanel filters = new JPanel(new GridLayout(0, 2, 8, 8));
        filters.add(new JLabel("Study year"));
        filters.add(year);
        filters.add(new JLabel("Session"));
        filters.add(session);
        filters.add(new JLabel("Course status"));
        filters.add(scope);
        final JLabel hint = new JLabel(" ");
        final JPanel scopePanel = new JPanel(new BorderLayout(0, 8));
        scopePanel.add(filters, BorderLayout.CENTER);
        scopePanel.add(hint, BorderLayout.SOUTH);

        final JButton preview = new JButton("Preview");
        final JButton save = new JButton("Save PDF…");
        final JButton cancel = new JButton("Cancel");
        final JOptionPane options = new JOptionPane(scopePanel, JOptionPane.PLAIN_MESSAGE,
                JOptionPane.DEFAULT_OPTION, null, new Object[]{preview, save, cancel}, save);
        final JDialog dialog = options.createDialog(this, "Export Timetable as PDF");
        dialog.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);

        final Map<Integer, byte[]> documents = new HashMap<>();
        final Runnable refreshScopes = () -> {
            documents.clear();
            final int previousScope = scope.getSelectedIndex();
            final List<String> labels = exportController.scopeLabels(
                    exportYear(year.getSelectedIndex()), exportSession(session.getSelectedIndex()));
            scope.setModel(new DefaultComboBoxModel<>(labels.toArray(new String[0])));
            scope.setSelectedIndex(Math.max(0, previousScope));
        };
        scope.addActionListener(event -> {
            final String label = (String) scope.getSelectedItem();
            hint.setText(label != null && label.endsWith("(0)") ? "No matching courses." : " ");
        });
        year.addActionListener(event -> refreshScopes.run());
        session.addActionListener(event -> refreshScopes.run());
        refreshScopes.run();
        dialog.pack();

        preview.addActionListener(event -> TimetablePdfPreview.showPreview(dialog,
                documents.computeIfAbsent(scope.getSelectedIndex(), index -> preparePdf(
                        year.getSelectedIndex(), session.getSelectedIndex(), index))));
        save.addActionListener(event -> {
            final byte[] document = documents.computeIfAbsent(scope.getSelectedIndex(), index -> preparePdf(
                    year.getSelectedIndex(), session.getSelectedIndex(), index));
            dialog.dispose();
            saveTimetable(document);
        });
        cancel.addActionListener(event -> dialog.dispose());

        try {
            dialog.setVisible(true);
        }
        finally {
            dialog.dispose();
        }
    }

    private byte[] preparePdf(int yearIndex, int sessionIndex, int scopeIndex) {
        final CourseStatus status = scopeIndex == 1 ? CourseStatus.PLANNED
                : scopeIndex == 2 ? CourseStatus.COMPLETED : null;
        return exportController.preparePreview(exportYear(yearIndex), exportSession(sessionIndex), status);
    }

    private Integer exportYear(int index) {
        return index == 0 ? null : yearBox.getItemAt(index - 1);
    }

    private static CourseSession exportSession(int index) {
        return index == 0 ? null : CourseSession.values()[index - 1];
    }

    private void saveTimetable(byte[] document) {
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

        exportController.execute(destination, document);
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
        final CoursePlanState state =
                viewModel.getState();

        planGrid.setCourses(state.getPlannedCourses());
        planGrid.setPrerequisites(state.getPrerequisites());
        planGrid.setRequiredFor(state.getRequiredFor());
        loadMissingPrerequisites(state);
        refreshPlanActionButtons();

        final List<String> matchingCourseIds = state.getMatchingCourseIds();
        if (!displayedCourseIds.equals(matchingCourseIds)) {
            displayedCourseIds = matchingCourseIds;
            courseResults.setModel(new DefaultComboBoxModel<>(matchingCourseIds.toArray(new String[0])));
            courseResults.setSelectedIndex(matchingCourseIds.size() == 1 ? 0 : -1);
        }
        final List<SearchResultRow> results = state.getSearchResults();
        if (!displayedResults.equals(results)) {
            displayedResults = results;
            resultsModel.clear();
            for (SearchResultRow row : results) {
                resultsModel.addElement(row);
            }
        }
        refreshAddButton();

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
        refreshAddButton();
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
