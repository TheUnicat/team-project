package use_case.search_course;

import entity.Course;
import interface_adapter.course_plan.CoursePlanState;
import interface_adapter.course_plan.CoursePlanViewModel;
import interface_adapter.course_plan.SearchResultRow;
import interface_adapter.course_plan.search_course.SearchCoursePresenter;
import org.junit.Test;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class SearchCourseInteractorTest {

    /** A catalog with fixed courses that records how it was asked. */
    private static class FakeCatalog implements SearchCourseDataAccessInterface {
        final List<Course> courses;
        final List<String> exactLookups = new ArrayList<>();
        final List<String> searches = new ArrayList<>();
        boolean failing;

        FakeCatalog(List<Course> courses) {
            this.courses = courses;
        }

        @Override
        public Optional<Course> findCourseById(String courseId) {
            exactLookups.add(courseId);
            return courses.stream().filter(c -> c.getCourseId().equals(courseId)).findFirst();
        }

        @Override
        public List<String> findCourseIdsByPrefix(String prefix) {
            throw new AssertionError("The interactor should ask for full courses, not codes only");
        }

        @Override
        public List<Course> findCoursesByCodeOrTitle(String query) {
            searches.add(query);
            if (failing) {
                throw new UncheckedIOException(new IOException("network down"));
            }
            final List<Course> matches = new ArrayList<>();
            for (Course course : courses) {
                if (course.getCourseId().startsWith(query)
                        || course.getTitle().toUpperCase(Locale.ROOT).contains(query)) {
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
            new SearchCourseInteractor(catalog, new SearchCoursePresenter(viewModel, Runnable::run));

    private CoursePlanState search(String query) {
        interactor.execute(new SearchCourseInputData(query));
        return viewModel.getState();
    }

    @Test
    public void codePrefixListsMatchesWithTitlesAndPrerequisites() {
        final CoursePlanState state = search("  csc1 ");

        assertEquals(List.of("CSC1"), catalog.searches);
        assertEquals(List.of("CSC108H1", "CSC148H1"), state.getMatchingCourseIds());
        final List<SearchResultRow> rows = state.getSearchResults();
        assertEquals(2, rows.size());
        assertEquals("CSC148H1  Introduction to Computer Science", rows.get(1).toString());
        assertEquals("CSC108H1", rows.get(1).getPrerequisiteText());
        assertEquals("", state.getErrorMessage());
    }

    @Test
    public void titleWordsFindCourses() {
        final CoursePlanState state = search("calculus");

        assertEquals(List.of("MAT135H1"), state.getMatchingCourseIds());
        assertEquals("Calculus I", state.getSearchResults().get(0).getTitle());
        assertTrue(state.getSuccessMessage().startsWith("MAT135H1 was found."));
    }

    @Test
    public void fullCodeUsesTheExactLookupAndKeepsItsTitle() {
        final CoursePlanState state = search("csc148h1");

        assertEquals(List.of("CSC148H1"), catalog.exactLookups);
        assertTrue(catalog.searches.isEmpty());
        assertEquals("CSC148H1  Introduction to Computer Science", state.getSearchResults().get(0).toString());
    }

    @Test
    public void noMatchesClearsOldResults() {
        search("CSC");
        final CoursePlanState state = search("XYZ");

        assertTrue(state.getSearchResults().isEmpty());
        assertTrue(state.getMatchingCourseIds().isEmpty());
        assertEquals("No courses found for XYZ.", state.getErrorMessage());
    }

    @Test
    public void catalogFailureShowsAMessage() {
        catalog.failing = true;
        final CoursePlanState state = search("CSC");

        assertEquals("Unable to reach the course catalog. Please try again.", state.getErrorMessage());
        assertTrue(state.getSearchResults().isEmpty());
    }

    @Test
    public void catalogsThatOnlyKnowCodesStillWork() {
        final SearchCourseDataAccessInterface codesOnly = new SearchCourseDataAccessInterface() {
            @Override
            public Optional<Course> findCourseById(String courseId) {
                return Optional.empty();
            }

            @Override
            public List<String> findCourseIdsByPrefix(String prefix) {
                return List.of("CSC207H1", "CSC209H1");
            }
        };
        new SearchCourseInteractor(codesOnly, new SearchCoursePresenter(viewModel, Runnable::run))
                .execute(new SearchCourseInputData("csc20"));

        assertEquals(List.of("CSC207H1", "CSC209H1"), viewModel.getState().getMatchingCourseIds());
        assertEquals("CSC207H1", viewModel.getState().getSearchResults().get(0).toString());
    }

    @Test
    public void loadsPrerequisitesForPlannedCourses() {
        interactor.loadPrerequisites(List.of(" csc148h1 ", "CSC108H1", "CSC148H1", "XYZ999H1"));

        // Each code is looked up once; an unknown course is left out, and "" means none listed.
        assertEquals(List.of("CSC148H1", "CSC108H1", "XYZ999H1"), catalog.exactLookups);
        assertEquals(Map.of("CSC148H1", "CSC108H1", "CSC108H1", ""), viewModel.getState().getPrerequisites());
    }

    @Test
    public void searchResultsWithTitlesAlsoProvideHoverPrerequisites() {
        search("CSC1");

        assertEquals("CSC108H1", viewModel.getState().getPrerequisites().get("CSC148H1"));
        assertTrue(catalog.exactLookups.isEmpty());
    }

    @Test
    public void catalogFailureWhileLoadingPrerequisitesIsQuiet() {
        final SearchCourseDataAccessInterface down = new SearchCourseDataAccessInterface() {
            @Override
            public Optional<Course> findCourseById(String courseId) {
                throw new UncheckedIOException(new IOException("network down"));
            }

            @Override
            public List<String> findCourseIdsByPrefix(String prefix) {
                return List.of();
            }
        };
        new SearchCourseInteractor(down, new SearchCoursePresenter(viewModel, Runnable::run))
                .loadPrerequisites(List.of("CSC148H1"));

        assertTrue(viewModel.getState().getPrerequisites().isEmpty());
        assertEquals("", viewModel.getState().getErrorMessage());
    }


    @Test
    public void loadsTheCoursesThatRequireEachCourse() {
        final List<String> asked = new ArrayList<>();
        final SearchCourseDataAccessInterface withReverseSearch = new SearchCourseDataAccessInterface() {
            @Override
            public Optional<Course> findCourseById(String courseId) {
                return Optional.empty();
            }

            @Override
            public List<String> findCourseIdsByPrefix(String prefix) {
                return List.of();
            }

            @Override
            public List<String> findCourseIdsRequiring(String courseId) {
                asked.add(courseId);
                return courseId.equals("CSC108H1") ? List.of("CSC148H1", "CSC271H1") : List.of();
            }
        };
        new SearchCourseInteractor(withReverseSearch, new SearchCoursePresenter(viewModel, Runnable::run))
                .loadRequiredFor(List.of(" csc108h1 ", "CSC495H1", "CSC108H1"));

        // Each code is asked once; an empty list means no course requires it.
        assertEquals(List.of("CSC108H1", "CSC495H1"), asked);
        assertEquals(Map.of("CSC108H1", List.of("CSC148H1", "CSC271H1"), "CSC495H1", List.of()),
                viewModel.getState().getRequiredFor());
    }

    @Test
    public void catalogsWithoutReverseSearchReportNoRequiringCourses() {
        interactor.loadRequiredFor(List.of("CSC108H1"));

        assertEquals(Map.of("CSC108H1", List.of()), viewModel.getState().getRequiredFor());
    }

    @Test
    public void catalogFailureWhileLoadingRequiredForIsQuiet() {
        final SearchCourseDataAccessInterface down = new SearchCourseDataAccessInterface() {
            @Override
            public Optional<Course> findCourseById(String courseId) {
                return Optional.empty();
            }

            @Override
            public List<String> findCourseIdsByPrefix(String prefix) {
                return List.of();
            }

            @Override
            public List<String> findCourseIdsRequiring(String courseId) {
                throw new UncheckedIOException(new IOException("network down"));
            }
        };
        new SearchCourseInteractor(down, new SearchCoursePresenter(viewModel, Runnable::run))
                .loadRequiredFor(List.of("CSC108H1"));

        assertTrue(viewModel.getState().getRequiredFor().isEmpty());
        assertEquals("", viewModel.getState().getErrorMessage());
    }
}
