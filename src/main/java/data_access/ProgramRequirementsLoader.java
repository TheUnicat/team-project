package data_access;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import entity.Requirement;

import java.io.IOException;
import java.io.InputStream;

/**
 * Reads program requirements from the bundled program catalog.
 */
public class ProgramRequirementsLoader {

    /**
     * Loads one direct second-year course requirement for the selected program.
     *
     * @param programId the program ID to look up
     * @param courseId the exact course ID to look up
     * @return the matching course requirement
     * @throws IOException if the bundled catalog cannot be opened or read
     * @throws IllegalArgumentException if the program or course is absent
     */
    public Requirement loadSecondYearCourseRequirement(
            String programId, String courseId) throws IOException {
        try (InputStream input =
                     ProgramRequirementsLoader.class.getResourceAsStream("/programs.json")) {
            if (input == null) {
                throw new IOException("Could not find /programs.json on the classpath");
            }

            JsonNode root = new ObjectMapper().readTree(input);
            for (JsonNode programNode : root.path("programs")) {
                if (programId.equals(programNode.path("programId").asText())) {
                    return readSecondYearCourseRequirement(programNode, courseId);
                }
            }
        }

        throw new IllegalArgumentException("Program not found: " + programId);
    }

    private static Requirement readSecondYearCourseRequirement(
            JsonNode programNode, String courseId) {
        JsonNode allOf = programNode.path("requirements")
                .path("secondYear")
                .path("allOf");

        for (JsonNode entry : allOf) {
            if (entry.isTextual() && courseId.equals(entry.asText())) {
                return new Requirement(entry.asText());
            }
        }

        throw new IllegalArgumentException(
                "Missing second-year course requirement: " + courseId);
    }
}