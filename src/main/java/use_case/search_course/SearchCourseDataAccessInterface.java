package use_case.search_course;

import entity.Course;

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
     * Finds courses whose code starts with the query or whose title contains it.
     *
     * @param query a code prefix such as {@code CSC1} or words such as {@code calculus}
     * @return the matching courses sorted by code, without descriptions; empty if none match
     */
    List<Course> searchCourses(String query);
}
