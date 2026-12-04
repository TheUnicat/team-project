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
import javax.swing.UIManager;
import javax.swing.border.Border;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Displays one horizontal band per study year and four term columns.
 * Courses spanning two terms are displayed as a single selectable entry.
 */
final class CoursePlanGrid extends JPanel implements Scrollable {
    private static final List<String> TERMS = List.of("Fall", "Winter", "Summer I", "Summer II");
    private static final int LANE_HEIGHT = 38;

    private final int studyYears;
    private final Runnable selectionChanged;
    private final Border cellBorder;

    private List<CoursePlanRow> courses = List.of();
    private int selectedIndex = -1;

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
        render();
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

    private void render() {
        removeAll();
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
        button.setToolTipText(course.toString());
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
