package view;

import entity.CourseSession;
import entity.CourseStatus;
import interface_adapter.course_plan.CoursePlanRow;
import org.junit.BeforeClass;
import org.junit.Test;

import javax.swing.SwingUtilities;
import java.awt.GridBagLayout;
import java.awt.Point;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public class CoursePlanGridDropTest {
    @BeforeClass
    public static void useHeadlessSwing() {
        System.setProperty("java.awt.headless", "true");
    }

    /** One drop the grid reported. */
    private static final class Drop {
        final String courseId;
        final int year;
        final CourseSession session;

        Drop(String courseId, int year, CourseSession session) {
            this.courseId = courseId;
            this.year = year;
            this.session = session;
        }
    }

    private final List<Drop> drops = new ArrayList<>();

    private CoursePlanGrid laidOutGrid(List<CoursePlanRow> courses) {
        final CoursePlanGrid grid = new CoursePlanGrid(5, () -> { });
        grid.setCourseDropListener((id, year, session) -> drops.add(new Drop(id, year, session)));
        grid.setCourses(courses);
        grid.setSize(800, grid.getPreferredSize().height);
        grid.doLayout();
        return grid;
    }

    /** The centre of a grid cell, in grid coordinates. */
    private static Point centreOf(CoursePlanGrid grid, int column, int row) {
        final GridBagLayout layout = (GridBagLayout) grid.getLayout();
        final Point origin = layout.getLayoutOrigin();
        final int[][] sizes = layout.getLayoutDimensions();
        int x = origin.x;
        for (int c = 0; c < column; c++) {
            x += sizes[0][c];
        }
        int y = origin.y;
        for (int r = 0; r < row; r++) {
            y += sizes[1][r];
        }
        return new Point(x + sizes[0][column] / 2, y + sizes[1][row] / 2);
    }

    @Test
    public void sessionFollowsTermColumnAndCourseLength() {
        assertEquals(CourseSession.FALL, CoursePlanGrid.sessionFor("CSC148H1", 0));
        assertEquals(CourseSession.WINTER, CoursePlanGrid.sessionFor("CSC148H1", 1));
        assertEquals(CourseSession.SUMMER_FIRST, CoursePlanGrid.sessionFor("CSC148H1", 2));
        assertEquals(CourseSession.SUMMER_SECOND, CoursePlanGrid.sessionFor("CSC148H1", 3));
        assertEquals(CourseSession.FALL_WINTER, CoursePlanGrid.sessionFor("MAT133Y1", 0));
        assertEquals(CourseSession.FALL_WINTER, CoursePlanGrid.sessionFor("MAT133Y1", 1));
        assertEquals(CourseSession.SUMMER_FULL, CoursePlanGrid.sessionFor("MAT133Y1", 2));
        assertEquals(CourseSession.SUMMER_FULL, CoursePlanGrid.sessionFor("MAT133Y1", 3));
        assertEquals(CourseSession.FALL, CoursePlanGrid.sessionFor("CSC207", 0));
    }

    @Test
    public void dropOnTermCellReportsYearAndSession() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            final CoursePlanGrid grid = laidOutGrid(List.of());
            // Row 0 is the heading; with an empty plan each year has one row, so year 2 is row 2.
            assertArrayEquals(new int[]{2, 1}, grid.termCellAt(centreOf(grid, 2, 2)));

            assertTrue(grid.dropCourse("csc148h1", centreOf(grid, 2, 2)));
            assertTrue(grid.dropCourse("MAT133Y1  Calculus and Linear Algebra", centreOf(grid, 3, 4)));
        });
        assertEquals(2, drops.size());
        assertEquals("CSC148H1", drops.get(0).courseId);
        assertEquals(2, drops.get(0).year);
        assertEquals(CourseSession.WINTER, drops.get(0).session);
        assertEquals("MAT133Y1", drops.get(1).courseId);
        assertEquals(4, drops.get(1).year);
        assertEquals(CourseSession.SUMMER_FULL, drops.get(1).session);
    }

    @Test
    public void dropOnHeadingsIsIgnored() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            final CoursePlanGrid grid = laidOutGrid(List.of());
            assertNull(grid.termCellAt(centreOf(grid, 1, 0)));   // "Fall" heading
            assertNull(grid.termCellAt(centreOf(grid, 0, 1)));   // "Year 1" label
            assertFalse(grid.dropCourse("CSC148H1", centreOf(grid, 0, 1)));
            assertFalse(grid.dropCourse("   ", centreOf(grid, 1, 1)));
        });
        assertTrue(drops.isEmpty());
    }

    @Test
    public void dropFindsYearWhenEarlierYearsHaveSeveralLanes() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            // Two Fall courses in year 1 make year 1 two rows tall, so year 2 starts at row 3.
            final CoursePlanGrid grid = laidOutGrid(List.of(
                    new CoursePlanRow("CSC108H1", 1, CourseSession.FALL, CourseStatus.PLANNED),
                    new CoursePlanRow("MAT135H1", 1, CourseSession.FALL, CourseStatus.PLANNED)));
            assertArrayEquals(new int[]{1, 0}, grid.termCellAt(centreOf(grid, 1, 2)));
            assertArrayEquals(new int[]{2, 0}, grid.termCellAt(centreOf(grid, 1, 3)));
        });
    }

    @Test
    public void hoverTextAddsPrerequisitesOnceTheyAreKnown() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            final CoursePlanRow csc148 = new CoursePlanRow("csc148h1", 1, CourseSession.WINTER, CourseStatus.PLANNED);
            final CoursePlanRow csc108 = new CoursePlanRow("CSC108H1", 1, CourseSession.FALL, CourseStatus.PLANNED);
            final CoursePlanGrid grid = laidOutGrid(List.of(csc148, csc108));
            assertEquals(csc148.toString(), grid.hoverText(csc148));

            grid.setPrerequisites(java.util.Map.of("CSC148H1", "CSC108H1/ (equivalent programming experience)",
                    "CSC108H1", ""));
            assertEquals(csc148 + " — Prerequisites: CSC108H1/ (equivalent programming experience)",
                    grid.hoverText(csc148));
            assertEquals(csc108 + " — No prerequisites listed", grid.hoverText(csc108));
        });
    }


    @Test
    public void hoverTextAddsTheCoursesThatRequireACourse() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            final CoursePlanRow csc108 = new CoursePlanRow("CSC108H1", 1, CourseSession.FALL, CourseStatus.PLANNED);
            final CoursePlanGrid grid = laidOutGrid(List.of(csc108));

            grid.setRequiredFor(java.util.Map.of("CSC108H1", List.of("CSC148H1", "CSC271H1")));
            assertEquals(csc108 + " — Required for: CSC148H1, CSC271H1", grid.hoverText(csc108));

            grid.setPrerequisites(java.util.Map.of("CSC108H1", ""));
            assertEquals(csc108 + " — No prerequisites listed — Required for: CSC148H1, CSC271H1",
                    grid.hoverText(csc108));
        });
    }

    @Test
    public void requiredForTextListsTenCoursesAndCountsTheRest() {
        assertEquals("Not a prerequisite for other courses", CoursePlanGrid.requiredForText(List.of()));
        assertEquals("Required for: CSC207H1", CoursePlanGrid.requiredForText(List.of("CSC207H1")));

        final List<String> many = new ArrayList<>();
        for (int i = 0; i < 13; i++) {
            many.add("CSC3" + (10 + i) + "H1");
        }
        assertEquals("Required for: CSC310H1, CSC311H1, CSC312H1, CSC313H1, CSC314H1, CSC315H1, CSC316H1, "
                + "CSC317H1, CSC318H1, CSC319H1 and 3 more", CoursePlanGrid.requiredForText(many));

        // A full catalog page (50 courses) may be incomplete, so the count is a lower bound.
        while (many.size() < 50) {
            many.add("MAT" + (100 + many.size()) + "H1");
        }
        assertTrue(CoursePlanGrid.requiredForText(many).endsWith(" and 40+ more"));
    }
}
