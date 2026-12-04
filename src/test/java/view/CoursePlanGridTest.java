package view;

import entity.CourseSession;
import entity.CourseStatus;
import interface_adapter.course_plan.CoursePlanRow;
import org.junit.BeforeClass;
import org.junit.Test;

import javax.swing.JPanel;
import javax.swing.JToggleButton;
import javax.swing.SwingUtilities;
import java.awt.Component;
import java.awt.GridBagLayout;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNull;

public class CoursePlanGridTest {
    @BeforeClass
    public static void useHeadlessSwing() {
        System.setProperty("java.awt.headless", "true");
    }

    @Test
    public void placesCoursesInTermColumnsWithoutOverlappingSpans() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            final CoursePlanGrid grid = new CoursePlanGrid(5, () -> { });
            grid.setCourses(List.of(
                    row("FALL", 2, CourseSession.FALL, CourseStatus.PLANNED),
                    row("WINTER", 2, CourseSession.WINTER, CourseStatus.PLANNED),
                    row("YEAR", 2, CourseSession.FALL_WINTER, CourseStatus.PLANNED),
                    row("SUMMER", 2, CourseSession.SUMMER_FULL, CourseStatus.PLANNED),
                    row("SUMMER2", 2, CourseSession.SUMMER_SECOND, CourseStatus.PLANNED),
                    row("LATER", 4, CourseSession.SUMMER_FIRST, CourseStatus.PLANNED)));
            grid.setSize(800, grid.getPreferredSize().height);
            grid.doLayout();

            final GridBagLayout layout = (GridBagLayout) grid.getLayout();
            final var fall = layout.getConstraints(button(grid, "FALL").getParent());
            final var winter = layout.getConstraints(button(grid, "WINTER").getParent());
            final var fullYear = layout.getConstraints(button(grid, "YEAR").getParent());
            final var fullSummer = layout.getConstraints(button(grid, "SUMMER").getParent());
            final var summerSecond = layout.getConstraints(button(grid, "SUMMER2").getParent());
            final var later = layout.getConstraints(button(grid, "LATER").getParent());

            assertEquals(1, fall.gridx);
            assertEquals(2, winter.gridx);
            assertEquals(fall.gridy, winter.gridy);
            assertEquals(1, fullYear.gridx);
            assertEquals(2, fullYear.gridwidth);
            assertNotEquals(fall.gridy, fullYear.gridy);
            assertEquals(3, fullSummer.gridx);
            assertEquals(2, fullSummer.gridwidth);
            assertEquals(4, summerSecond.gridx);
            assertNotEquals(fullSummer.gridy, summerSecond.gridy);
            assertEquals(3, later.gridx);
            assertEquals(2, later.gridy - summerSecond.gridy);
            assertEquals(button(grid, "FALL").getParent().getWidth() + button(grid, "WINTER").getParent().getWidth(),
                    button(grid, "YEAR").getParent().getWidth());
        });
    }

    @Test
    public void usesOriginalPlanOrderAndClearsSelectionWhenAnEntryIsRemoved() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            final AtomicInteger selected = new AtomicInteger();
            final CoursePlanGrid grid = new CoursePlanGrid(5, selected::incrementAndGet);
            final CoursePlanRow later = row("CSC207H1", 3, CourseSession.WINTER, CourseStatus.PLANNED);
            final CoursePlanRow earlier = row("CSC207H1", 1, CourseSession.FALL, CourseStatus.PLANNED);
            grid.setCourses(List.of(later, earlier));

            button(grid, earlier).doClick(0);
            assertEquals(1, selected.get());
            assertEquals(1, grid.getSelectedIndex());
            assertEquals(earlier, grid.getSelectedCourse());

            final CoursePlanRow completed = row("CSC207H1", 1, CourseSession.FALL, CourseStatus.COMPLETED);
            grid.setCourses(List.of(later, completed));
            assertEquals(1, grid.getSelectedIndex());
            assertEquals(completed, grid.getSelectedCourse());
            assertEquals("CSC207H1 · Completed", button(grid, completed).getText());

            grid.setCourses(List.of(later));
            assertEquals(-1, grid.getSelectedIndex());
            assertNull(grid.getSelectedCourse());
        });
    }

    private static CoursePlanRow row(String id, int year, CourseSession session, CourseStatus status) {
        return new CoursePlanRow(id, year, session, status);
    }

    private static JToggleButton button(CoursePlanGrid grid, String courseId) {
        return findButton(grid, courseId + " · ", false);
    }

    private static JToggleButton button(CoursePlanGrid grid, CoursePlanRow course) {
        return findButton(grid, course.toString(), true);
    }

    private static JToggleButton findButton(CoursePlanGrid grid, String text, boolean tooltip) {
        for (Component cell : grid.getComponents()) {
            for (Component component : ((JPanel) cell).getComponents()) {
                if (component instanceof JToggleButton) {
                    final JToggleButton button = (JToggleButton) component;
                    if (tooltip ? text.equals(button.getToolTipText()) : button.getText().startsWith(text)) {
                        return button;
                    }
                }
            }
        }
        throw new AssertionError("No timetable button for " + text);
    }
}
