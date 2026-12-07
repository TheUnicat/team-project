package use_case.search_course;

import entity.Course;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public interface SearchCourseDataAccessInterface {
    /**
     * Finds a course by its official course code.
     *
     * @param courseId the full course code, such as {@code CSC207H1}
     * @return the matching course, or an empty Optional if no match is found
     */
    Optional<Course> findCourseById(String courseId);

    /**
     * Finds course codes that start with the given prefix in the default catalog.
     *
     * @param prefix the normalized course code prefix
     * @return matching official course codes in catalog order
     */
    List<String> findCourseIdsByPrefix(String prefix);

    /**
     * Finds courses whose code starts with the query or whose title contains it, with their
     * titles and prerequisites. Catalogs that only know codes can rely on this default, which
     * uses {@link #findCourseIdsByPrefix(String)} and leaves titles and prerequisites empty.
     *
     * @param query a normalized code prefix such as {@code CSC20} or title words such as {@code CALCULUS}
     * @return the matching courses sorted by code, empty if none match
     */
    default List<Course> findCoursesByCodeOrTitle(String query) {
        final List<Course> courses = new ArrayList<>();
        for (String courseId : findCourseIdsByPrefix(query)) {
            courses.add(new Course(courseId, 0, false, 0));
        }
        return courses;
    }


    /**
     * Finds the courses that list the given course in their prerequisites.
     * Catalogs that cannot search prerequisites can rely on this default, which finds none.
     *
     * @param courseId the full course code, such as {@code CSC148H1}
     * @return the official codes of the courses that require it, sorted by code
     */
    default List<String> findCourseIdsRequiring(String courseId) {
        return List.of();
    }
}
