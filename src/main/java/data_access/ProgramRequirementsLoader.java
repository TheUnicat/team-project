package data_access;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import entity.Requirement;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

/**
 * Reads program requirements from the bundled program catalog.
 */
public class ProgramRequirementsLoader {

    /**
     * Loads all second-year requirements in catalog order.
     *
     * @param programId the program ID to look up
     * @return the direct course requirements and groups of alternatives
     * @throws IOException if the bundled catalog cannot be opened or read
     * @throws IllegalArgumentException if the program or its rules cannot be read
     */
    public List<Requirement> loadSecondYearRequirements(String programId) throws IOException {
        List<Requirement> requirements = new ArrayList<>();

        for (JsonNode entry : readSecondYearAllOf(programId)) {
            if (entry.isTextual()) {
                requirements.add(new Requirement(entry.asText()));
            } else if ("anyOf".equals(entry.path("type").asText())) {
                requirements.add(readAnyOfRequirement(entry));
            } else {
                throw new IllegalArgumentException("Unsupported second-year requirement: " + entry);
            }
        }

        return List.copyOf(requirements);
    }

    /**
     * Loads one direct second-year course requirement.
     *
     * @param programId the program ID to look up
     * @param courseId the exact course ID to look up
     * @return the matching direct course requirement
     * @throws IOException if the bundled catalog cannot be opened or read
     * @throws IllegalArgumentException if the program or course is absent
     */
    public Requirement loadSecondYearCourseRequirement(
            String programId, String courseId) throws IOException {
        for (JsonNode entry : readSecondYearAllOf(programId)) {
            if (entry.isTextual() && courseId.equals(entry.asText())) {
                return new Requirement(entry.asText());
            }
        }

        throw new IllegalArgumentException(
                "Missing second-year course requirement: " + courseId);
    }

    private static JsonNode readSecondYearAllOf(String programId) throws IOException {
        try (InputStream input =
                     ProgramRequirementsLoader.class.getResourceAsStream("/programs.json")) {
            if (input == null) {
                throw new IOException("Could not find /programs.json on the classpath");
            }

            JsonNode root = new ObjectMapper().readTree(input);
            for (JsonNode programNode : root.path("programs")) {
                if (programId.equals(programNode.path("programId").asText())) {
                    JsonNode allOf = programNode.path("requirements")
                            .path("secondYear")
                            .path("allOf");
                    if (!allOf.isArray()) {
                        throw new IllegalArgumentException(
                                "Missing second-year requirements for program: " + programId);
                    }
                    return allOf;
                }
            }
        }

        throw new IllegalArgumentException("Program not found: " + programId);
    }

    private static Requirement readAnyOfRequirement(JsonNode entry) {
        JsonNode options = entry.path("options");
        if (!options.isArray()) {
            throw new IllegalArgumentException("Expected an array of course options");
        }

        List<String> courseIds = new ArrayList<>();
        for (JsonNode option : options) {
            if (!option.isTextual()) {
                throw new IllegalArgumentException("Expected a course ID: " + option);
            }
            courseIds.add(option.asText());
        }
        return Requirement.anyOf(courseIds);
    }
}