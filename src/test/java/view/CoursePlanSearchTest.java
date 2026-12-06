package view;

import entity.Course;
import interface_adapter.course_plan.CoursePlanViewModel;
import interface_adapter.course_plan.add_course.AddCourseController;
import interface_adapter.course_plan.search_course.SearchCourseController;
import interface_adapter.course_plan.search_course.SearchCoursePresenter;
import org.junit.BeforeClass;
import org.junit.Test;
import use_case.add_course.AddCourseInputBoundary;
import use_case.add_course.AddCourseInputData;
import use_case.search_course.SearchCourseDataAccessInterface;
import use_case.search_course.SearchCourseInteractor;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import java.awt.Component;
import java.awt.Container;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Predicate;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Exercises the search and add controls with an in-memory catalog fixture. */
public class CoursePlanSearchTest {
    private final AtomicReference<AddCourseInputData> addedCourse = new AtomicReference<>();
    private final AtomicReference<String> lastExactCode = new AtomicReference<>();
    private final AtomicReference<String> lastPrefix = new AtomicReference<>();
    private CoursePlanView view;
    private CoursePlanViewModel viewModel;

    @BeforeClass
    public static void useHeadlessSwing() {
        System.setProperty("java.awt.headless", "true");
    }

    @Test
    public void usesCanonicalCodesAndRequiresAChoiceForMultipleMatches() throws Exception {
        SwingUtilities.invokeAndWait(this::createView);

        search("  csc207 ");
        assertEquals("CSC207", lastPrefix.get());
        SwingUtilities.invokeAndWait(() -> {
            assertEquals("CSC207H1", matches().getSelectedItem());
            button("Add Course").doClick(0);
            assertEquals("CSC207H1", addedCourse.get().getCourseId());
        });

        search("CSC20");
        SwingUtilities.invokeAndWait(() -> {
            assertEquals(2, matches().getItemCount());
            assertEquals(-1, matches().getSelectedIndex());
            assertFalse(button("Add Course").isEnabled());
            matches().setSelectedIndex(1);
            button("Add Course").doClick(0);
            assertEquals("CSC209H1", addedCourse.get().getCourseId());
        });

        search("csc207h1");
        assertEquals("CSC207H1", lastExactCode.get());
        SwingUtilities.invokeAndWait(() -> assertEquals("CSC207H1", matches().getSelectedItem()));

        search("XYZ");
        SwingUtilities.invokeAndWait(() -> {
            assertEquals(0, matches().getItemCount());
            assertFalse(button("Add Course").isEnabled());
            assertTrue(viewModel.getState().getErrorMessage().contains("No courses found"));
        });

        search("BAD");
        SwingUtilities.invokeAndWait(() ->
                assertTrue(viewModel.getState().getErrorMessage().contains("Unable to reach")));
    }

    private void createView() {
        viewModel = new CoursePlanViewModel();
        view = new CoursePlanView(viewModel, null);
        view.setAddCourseController(new AddCourseController(new AddCourseInputBoundary() {
            @Override
            public void execute(AddCourseInputData inputData) {
                addedCourse.set(inputData);
            }

            @Override
            public void loadCoursePlan(String username) {
                // This fixture exercises searching and adding without logging in.
            }
        }));
        final SearchCourseDataAccessInterface catalog = new SearchCourseDataAccessInterface() {
            @Override
            public Optional<Course> findCourseById(String courseId) {
                lastExactCode.set(courseId);
                return Optional.of(new Course(courseId, 2, false, 0.5));
            }

            @Override
            public List<String> findCourseIdsByPrefix(String prefix) {
                lastPrefix.set(prefix);
                switch (prefix) {
                    case "CSC207": return List.of("CSC207H1");
                    case "CSC20": return List.of("CSC207H1", "CSC209H1");
                    case "BAD": throw new UncheckedIOException(new IOException("Network unavailable"));
                    default: return List.of();
                }
            }
        };
        view.setSearchCourseController(new SearchCourseController(new SearchCourseInteractor(
                catalog, new SearchCoursePresenter(viewModel, SwingUtilities::invokeLater))));
    }

    private void search(String query) throws Exception {
        final CountDownLatch finished = new CountDownLatch(1);
        SwingUtilities.invokeAndWait(() -> {
            final JButton search = button("Search");
            search.addPropertyChangeListener("enabled", event -> {
                if (Boolean.TRUE.equals(event.getNewValue())) {
                    finished.countDown();
                }
            });
            find(view, JTextField.class, field -> true).setText(query);
            search.doClick(0);
        });
        assertTrue("Search did not finish", finished.await(5, TimeUnit.SECONDS));
    }

    private JButton button(String text) {
        return find(view, JButton.class, button -> text.equals(button.getText()));
    }

    private JComboBox<?> matches() {
        return find(view, JComboBox.class,
                box -> "Matching courses".equals(box.getAccessibleContext().getAccessibleName()));
    }

    private static <T extends JComponent> T find(Container parent, Class<T> type, Predicate<T> matches) {
        for (Component child : parent.getComponents()) {
            if (type.isInstance(child) && matches.test(type.cast(child))) {
                return type.cast(child);
            }
            if (child instanceof Container) {
                final T nested = find((Container) child, type, matches);
                if (nested != null) {
                    return nested;
                }
            }
        }
        return null;
    }
}
