package use_case.search_course;

import entity.Course;
import interface_adapter.course_plan.CoursePlanState;
import interface_adapter.course_plan.CoursePlanViewModel;
import interface_adapter.course_plan.SearchResultRow;
import interface_adapter.course_plan.search_course.SearchCoursePresenter;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class SearchCourseInteractorTest {

    /** A catalog that returns fixed courses and records what it was asked. */
    private static class FakeCatalog implements SearchCourseDataAccessInterface {
        final List<Course> courses;
        final List<String> queries = new ArrayList<>();
        boolean failing;

        FakeCatalog(List<Course> courses) {
            this.courses = courses;
        }

        @Override
        public Optional<Course> findCourseById(String courseId) {
            return courses.stream().filter(c -> c.getCourseId().equals(courseId)).findFirst();
        }

        @Override
        public List<Course> searchCourses(String query) {
            queries.add(query);
            if (failing) {
                throw new RuntimeException("network down");
            }
            final List<Course> matches = new ArrayList<>();
            for (Course course : courses) {
                if (course.getCourseId().startsWith(query.toUpperCase())
                        || course.getTitle().toLowerCase().contains(query.toLowerCase())) {
                    matches.add(course);
                }
            }
            return matches;
        }
    }

    private static Course course(String code, String title, String prerequisite) {
        return new Course(code, title, 1, false, 0.5, prerequisite, List.of(), "", List.of(), "");
    }

    private final FakeCatalog catalog = new FakeCatalog(List.of(
            course("CSC108H1", "Introduction to Computer Programming", ""),
            course("CSC148H1", "Introduction to Computer Science", "CSC108H1"),
            course("MAT135H1", "Calculus I", "High school level calculus")));
    private final CoursePlanViewModel viewModel = new CoursePlanViewModel();
    private final SearchCourseInteractor interactor =
            new SearchCourseInteractor(catalog, new SearchCoursePresenter(viewModel));

    private CoursePlanState search(String query) {
        interactor.execute(new SearchCourseInputData(query));
        return viewModel.getState();
    }

    @Test
    public void codePrefixListsAllMatchesWithoutSelectingOne() {
        final CoursePlanState state = search("  csc1 ");

        assertEquals(List.of("csc1"), catalog.queries);
        final List<SearchResultRow> rows = state.getSearchResults();
        assertEquals(2, rows.size());
        assertEquals("CSC108H1", rows.get(0).getCourseId());
        assertEquals("CSC148H1  Introduction to Computer Science", rows.get(1).toString());
        assertEquals("CSC108H1", rows.get(1).getPrerequisiteText());
        assertEquals("", state.getSelectedCourseId());
        assertEquals("2 courses match \"csc1\". Drag one onto the timetable to add it.", state.getSuccessMessage());
        assertEquals("", state.getErrorMessage());
    }

    @Test
    public void singleMatchIsSelectedForAdding() {
        final CoursePlanState state = search("calculus");

        assertEquals(1, state.getSearchResults().size());
        assertEquals("MAT135H1", state.getSelectedCourseId());
        assertEquals("MAT135H1 was found. Drag it onto the timetable to add it.", state.getSuccessMessage());
    }

    @Test
    public void blankQueryIsRejectedWithoutCallingTheCatalog() {
        final CoursePlanState state = search("   ");

        assertTrue(catalog.queries.isEmpty());
        assertEquals("Type a course code or title to search.", state.getErrorMessage());
    }

    @Test
    public void noMatchesClearsOldResults() {
        search("CSC");
        final CoursePlanState state = search("XYZ");

        assertTrue(state.getSearchResults().isEmpty());
        assertEquals("", state.getSelectedCourseId());
        assertEquals("No courses match \"XYZ\".", state.getErrorMessage());
    }

    @Test
    public void catalogFailureShowsAMessageInsteadOfCrashing() {
        catalog.failing = true;
        final CoursePlanState state = search("CSC");

        assertEquals("Could not reach the course catalog. Check your connection and try again.",
                state.getErrorMessage());
        assertTrue(state.getSearchResults().isEmpty());
    }
}
