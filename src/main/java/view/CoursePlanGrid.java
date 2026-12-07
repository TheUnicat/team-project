package view;

import entity.CourseSession;
import interface_adapter.course_plan.CoursePlanRow;

import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JToggleButton;
import javax.swing.Scrollable;
import javax.swing.SwingConstants;
import javax.swing.TransferHandler;
import javax.swing.UIManager;
import javax.swing.border.Border;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.datatransfer.DataFlavor;
import java.awt.datatransfer.UnsupportedFlavorException;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Displays one horizontal band per study year and four term columns.
 * Courses spanning two terms are displayed as a single selectable entry.
 * A course code dropped on a term cell is reported to the {@link CourseDropListener}.
 */
final class CoursePlanGrid extends JPanel implements Scrollable {
    private static final List<String> TERMS = List.of("Fall", "Winter", "Summer I", "Summer II");
    private static final int LANE_HEIGHT = 38;

    private final int studyYears;
    private final Runnable selectionChanged;
    private final Border cellBorder;

    private List<CoursePlanRow> courses = List.of();
    private Map<String, String> prerequisites = Map.of();
    private Map<String, List<String>> requiredFor = Map.of();

    /** How many "required for" course codes a hover text lists before summarising the rest. */
    private static final int MAX_REQUIRED_FOR_SHOWN = 10;

    /** The catalog returns at most this many courses, so a list this long may be incomplete. */
    private static final int CATALOG_PAGE_SIZE = 50;
    private int selectedIndex = -1;

    /** The study year shown in each grid row; 0 for the heading row. Rebuilt by {@link #render()}. */
    private final List<Integer> yearOfRow = new ArrayList<>();
    private CourseDropListener dropListener;

    /** Receives a course dropped on the timetable. */
    interface CourseDropListener {
        /**
         * Called when a course code is dropped on a term cell.
         *
         * @param courseId the dropped course code
         * @param studyYear the year band it was dropped on
         * @param session the session for that term column and the course's length
         */
        void courseDropped(String courseId, int studyYear, CourseSession session);
    }

    /**
     * Creates an empty timetable with a fixed number of study years.
     *
     * @param studyYears the number of year bands to display
     * @param selectionChanged the callback to run when a course button is selected
     */
    CoursePlanGrid(int studyYears, Runnable selectionChanged) {
        this.studyYears = studyYears;
        this.selectionChanged = selectionChanged;
        final GridBagLayout layout = new GridBagLayout();
        layout.columnWidths = new int[]{68, 146, 146, 146, 146};
        layout.columnWeights = new double[]{0, 1, 1, 1, 1};
        setLayout(layout);

        final Color line = UIManager.getColor("Separator.foreground");
        cellBorder = BorderFactory.createMatteBorder(0, 0, 1, 1, line == null ? Color.GRAY : line);
        setTransferHandler(new DropHandler());
        render();
    }

    /**
     * Sets who is told when a course is dropped on the timetable.
     *
     * @param listener the listener, or {@code null} to ignore drops
     */
    void setCourseDropListener(CourseDropListener listener) {
        this.dropListener = listener;
    }

    /**
     * Handles a course code dropped at a point in the grid.
     *
     * @param text the dropped text; its first word is taken as the course code
     * @param point the drop point in grid coordinates
     * @return whether the point was on a term cell and the drop was reported
     */
    boolean dropCourse(String text, Point point) {
        final String courseId = text == null ? "" : text.trim().split("\\s+")[0].toUpperCase();
        final int[] target = termCellAt(point);
        if (courseId.isEmpty() || target == null || dropListener == null) {
            return false;
        }
        dropListener.courseDropped(courseId, target[0], sessionFor(courseId, target[1]));
        return true;
    }

    /**
     * Finds the year band and term column under a point.
     *
     * @param point a point in grid coordinates
     * @return {year, zero-based term}, or {@code null} for headings and empty space
     */
    int[] termCellAt(Point point) {
        final Point cell = ((GridBagLayout) getLayout()).location(point.x, point.y);
        final int term = cell.x - 1;
        if (term < 0 || term >= TERMS.size() || cell.y < 1 || cell.y >= yearOfRow.size()) {
            return null;
        }
        final int year = yearOfRow.get(cell.y);
        return year > 0 ? new int[]{year, term} : null;
    }

    /**
     * Chooses the session for a course dropped in a term column. A full-year course (a Y in
     * the 7th character, as in MAT133Y1) dropped on Fall or Winter takes Fall-Winter, and one
     * dropped on either summer half takes the full summer.
     *
     * @param courseId the course code
     * @param term the zero-based term column: Fall, Winter, Summer I, Summer II
     * @return the session to plan the course in
     */
    static CourseSession sessionFor(String courseId, int term) {
        final boolean fullYear = courseId.length() > 6 && courseId.charAt(6) == 'Y';
        switch (term) {
            case 0:
                return fullYear ? CourseSession.FALL_WINTER : CourseSession.FALL;
            case 1:
                return fullYear ? CourseSession.FALL_WINTER : CourseSession.WINTER;
            case 2:
                return fullYear ? CourseSession.SUMMER_FULL : CourseSession.SUMMER_FIRST;
            case 3:
                return fullYear ? CourseSession.SUMMER_FULL : CourseSession.SUMMER_SECOND;
            default:
                throw new IllegalArgumentException("Unknown term column: " + term);
        }
    }

    /** Accepts text (a course code) dropped on a term cell. */
    private final class DropHandler extends TransferHandler {
        @Override
        public boolean canImport(TransferSupport support) {
            return support.isDrop()
                    && support.isDataFlavorSupported(DataFlavor.stringFlavor)
                    && termCellAt(support.getDropLocation().getDropPoint()) != null;
        }

        @Override
        public boolean importData(TransferSupport support) {
            if (!canImport(support)) {
                return false;
            }
            try {
                final String text = (String) support.getTransferable().getTransferData(DataFlavor.stringFlavor);
                return dropCourse(text, support.getDropLocation().getDropPoint());
            }
            catch (UnsupportedFlavorException | IOException e) {
                return false;
            }
        }
    }

    /**
     * Returns the selected entry's position in the original plan order.
     *
     * @return the zero-based plan index, or {@code -1} if no course is selected
     */
    int getSelectedIndex() {
        return selectedIndex;
    }

    /** @return the selected course, or {@code null} if no course is selected */
    CoursePlanRow getSelectedCourse() {
        return selectedIndex < 0 ? null : courses.get(selectedIndex);
    }

    /**
     * Updates the timetable and clears the selection when removing a course may have shifted its index.
     *
     * @param updatedCourses the entries in their original plan order
     */
    void setCourses(List<CoursePlanRow> updatedCourses) {
        if (courses.equals(updatedCourses)) {
            return;
        }
        if (updatedCourses.size() < courses.size()) {
            selectedIndex = -1;
        }
        courses = List.copyOf(updatedCourses);
        render();
    }

    /**
     * Sets the prerequisites shown when the mouse rests on a course.
     *
     * @param prerequisitesByCourseId prerequisite sentences keyed by upper-case course code;
     *                                an empty sentence means the course has none
     */
    void setPrerequisites(Map<String, String> prerequisitesByCourseId) {
        if (prerequisites.equals(prerequisitesByCourseId)) {
            return;
        }
        prerequisites = Map.copyOf(prerequisitesByCourseId);
        render();
    }

    /**
     * Sets, for the hover text, which courses list each course as a prerequisite.
     *
     * @param requiredForByCourseId course codes that require each upper-case course code
     */
    void setRequiredFor(Map<String, List<String>> requiredForByCourseId) {
        if (requiredFor.equals(requiredForByCourseId)) {
            return;
        }
        requiredFor = Map.copyOf(requiredForByCourseId);
        render();
    }

    /**
     * The course's placement and status, followed by its prerequisites and the courses that
     * require it, each once it is known.
     */
    String hoverText(CoursePlanRow course) {
        final String courseId = course.getCourseId().toUpperCase(Locale.ROOT);
        final StringBuilder text = new StringBuilder(course.toString());
        final String known = prerequisites.get(courseId);
        if (known != null) {
            text.append(" — ").append(known.isEmpty() ? "No prerequisites listed" : "Prerequisites: " + known);
        }
        final List<String> requiring = requiredFor.get(courseId);
        if (requiring != null) {
            text.append(" — ").append(requiredForText(requiring));
        }
        return text.toString();
    }

    /**
     * Describes the courses that list a course as a prerequisite.
     *
     * @param requiring the codes of the courses that require it
     * @return for example "Required for: CSC207H1, CSC236H1 and 3 more"; the count ends in "+"
     *         when the catalog may know further courses
     */
    static String requiredForText(List<String> requiring) {
        if (requiring.isEmpty()) {
            return "Not a prerequisite for other courses";
        }
        final int shown = Math.min(requiring.size(), MAX_REQUIRED_FOR_SHOWN);
        final String listed = String.join(", ", requiring.subList(0, shown));
        return requiring.size() > shown
                ? "Required for: " + listed + " and " + (requiring.size() - shown)
                        + (requiring.size() >= CATALOG_PAGE_SIZE ? "+" : "") + " more"
                : "Required for: " + listed;
    }

    private void render() {
        removeAll();
        yearOfRow.clear();
        yearOfRow.add(0);
        addHeading("Year", 0, 0, 1);
        for (int term = 0; term < TERMS.size(); term++) {
            addHeading(TERMS.get(term), term + 1, 0, 1);
        }

        final ButtonGroup selection = new ButtonGroup();
        int nextRow = 1;
        for (int year = 1; year <= studyYears; year++) {
            nextRow += addYear(year, nextRow, selection);
        }

        final GridBagConstraints filler = constraints(0, nextRow, TERMS.size() + 1, 1);
        filler.weighty = 1;
        add(new JPanel(), filler);
        revalidate();
        repaint();
    }

    /**
     * Adds a year band with enough lanes to fit all its courses.
     *
     * @param year the study year to display
     * @param firstRow the first grid row in the band
     * @param selection the selection group shared by all year bands
     * @return the number of grid rows used by the band
     */
    private int addYear(int year, int firstRow, ButtonGroup selection) {
        final List<boolean[]> lanes = new ArrayList<>();
        lanes.add(new boolean[TERMS.size()]);
        for (int planIndex = 0; planIndex < courses.size(); planIndex++) {
            final CoursePlanRow course = courses.get(planIndex);
            if (course.getStudyYear() == year) {
                final int term = firstTerm(course.getSession());
                final int span = termSpan(course.getSession());
                final int lane = reserveLane(lanes, term, span);
                addCourse(course, planIndex, term + 1, firstRow + lane, span, selection);
            }
        }
        for (int lane = 0; lane < lanes.size(); lane++) {
            for (int term = 0; term < TERMS.size(); term++) {
                if (!lanes.get(lane)[term]) {
                    add(cell(), constraints(term + 1, firstRow + lane, 1, 1));
                }
            }
        }
        addHeading("Year " + year, 0, firstRow, lanes.size());
        for (int lane = 0; lane < lanes.size(); lane++) {
            yearOfRow.add(year);
        }
        return lanes.size();
    }

    /**
     * Reserves the first lane that can fit the entire course span, adding a lane if needed.
     *
     * @param lanes the term occupancy of each lane in the current year band
     * @param firstTerm the zero-based index of the first occupied term
     * @param span the number of consecutive terms occupied by the course
     * @return the zero-based index of the reserved lane
     */
    private static int reserveLane(List<boolean[]> lanes, int firstTerm, int span) {
        for (int index = 0; index < lanes.size(); index++) {
            final boolean[] lane = lanes.get(index);
            boolean available = true;
            for (int term = firstTerm; term < firstTerm + span; term++) {
                available &= !lane[term];
            }
            if (available) {
                Arrays.fill(lane, firstTerm, firstTerm + span, true);
                return index;
            }
        }
        final boolean[] lane = new boolean[TERMS.size()];
        Arrays.fill(lane, firstTerm, firstTerm + span, true);
        lanes.add(lane);
        return lanes.size() - 1;
    }

    private void addCourse(CoursePlanRow course, int planIndex, int column, int row,
                           int span, ButtonGroup selection) {
        final JToggleButton button = new JToggleButton(course.getCourseId() + " · " + course.getStatusLabel());
        button.putClientProperty("html.disable", true);
        button.setToolTipText(hoverText(course));
        button.getAccessibleContext().setAccessibleName(course.toString());
        button.setMargin(new Insets(2, 4, 2, 4));
        // The grid sets the column widths, so long labels cannot resize individual terms.
        button.setPreferredSize(new Dimension(0, LANE_HEIGHT - 8));
        selection.add(button);
        button.setSelected(planIndex == selectedIndex);
        button.addActionListener(event -> {
            selectedIndex = planIndex;
            selectionChanged.run();
        });

        final JPanel wrapper = cell();
        wrapper.setBorder(BorderFactory.createCompoundBorder(cellBorder,
                BorderFactory.createEmptyBorder(3, 4, 3, 4)));
        wrapper.add(button, BorderLayout.CENTER);
        add(wrapper, constraints(column, row, span, 1));
    }

    private JPanel cell() {
        final JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(cellBorder);
        panel.setPreferredSize(new Dimension(0, LANE_HEIGHT));
        return panel;
    }

    private void addHeading(String text, int column, int row, int rowSpan) {
        final JPanel panel = cell();
        final JLabel label = new JLabel(text, SwingConstants.CENTER);
        label.setFont(label.getFont().deriveFont(Font.BOLD));
        panel.add(label, BorderLayout.CENTER);
        add(panel, constraints(column, row, 1, rowSpan));
    }

    private static GridBagConstraints constraints(int column, int row, int columns, int rows) {
        final GridBagConstraints constraints = new GridBagConstraints();
        constraints.gridx = column;
        constraints.gridy = row;
        constraints.gridwidth = columns;
        constraints.gridheight = rows;
        constraints.fill = GridBagConstraints.BOTH;
        return constraints;
    }

    /**
     * Maps the session to its starting column, excluding the year heading.
     *
     * @param session the course's planned session
     * @return the zero-based index of its starting term
     */
    private static int firstTerm(CourseSession session) {
        switch (session) {
            case FALL:
            case FALL_WINTER:
                return 0;
            case WINTER:
                return 1;
            case SUMMER_FIRST:
            case SUMMER_FULL:
                return 2;
            case SUMMER_SECOND:
                return 3;
            default:
                throw new IllegalArgumentException("Unknown course session: " + session);
        }
    }

    /**
     * Returns the number of adjacent term columns occupied by a session.
     *
     * @param session the course's planned session
     * @return two for Fall–Winter or full summer, one otherwise
     */
    private static int termSpan(CourseSession session) {
        return session == CourseSession.FALL_WINTER || session == CourseSession.SUMMER_FULL ? 2 : 1;
    }

    @Override
    public Dimension getPreferredScrollableViewportSize() {
        return getPreferredSize();
    }

    @Override
    public int getScrollableUnitIncrement(Rectangle visibleRect, int orientation, int direction) {
        return LANE_HEIGHT;
    }

    @Override
    public int getScrollableBlockIncrement(Rectangle visibleRect, int orientation, int direction) {
        return orientation == SwingConstants.VERTICAL ? visibleRect.height : visibleRect.width;
    }

    /**
     * Lets the grid fill a wide viewport while preserving horizontal scrolling in a narrow one.
     *
     * @return whether the viewport is wide enough for the grid's preferred width
     */
    @Override
    public boolean getScrollableTracksViewportWidth() {
        return getParent() != null && getParent().getWidth() >= getPreferredSize().width;
    }

    @Override
    public boolean getScrollableTracksViewportHeight() {
        return false;
    }
}
