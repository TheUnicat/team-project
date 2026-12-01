package use_case.search_course;

import entity.Course;

import java.util.Optional;

public interface SearchCourseDataAccessInterface {
    /**
     * Finds a course by its official course code.
     *
     * @param courseId the full course code, such as {@code CSC207H1}
     * @return the matching course, or an empty Optional if no match is found
     */
    Optional<Course> findCourseById(String courseId);
}
