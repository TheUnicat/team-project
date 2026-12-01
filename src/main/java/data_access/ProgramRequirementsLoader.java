package data_access;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import entity.CourseCompletionRequirement;
import entity.CourseLevelRule;
import entity.CreditConstraint;
import entity.LaterYearRequirements;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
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
    public List<CourseCompletionRequirement> loadSecondYearRequirements(String programId) throws IOException {
        List<CourseCompletionRequirement> requirements = new ArrayList<>();

        for (JsonNode entry : readSecondYearAllOf(programId)) {
            requirements.add(readRequirement(entry));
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
    public CourseCompletionRequirement loadSecondYearCourseRequirement(
            String programId, String courseId) throws IOException {
        for (JsonNode entry : readSecondYearAllOf(programId)) {
            if (entry.isTextual() && courseId.equals(entry.asText())) {
                return new CourseCompletionRequirement(entry.asText());
            }
        }

        throw new IllegalArgumentException(
                "Missing second-year course requirement: " + courseId);
    }

    /**
     * Loads the computer science and mathematics requirements for First Year.
     *
     * @param programId the program ID to look up
     * @return the two First Year requirements
     * @throws IOException if the bundled catalog cannot be opened or read
     */
    public List<CourseCompletionRequirement> loadFirstYearRequirements(String programId) throws IOException {
        JsonNode firstYear = readProgramRequirements(programId).path("firstYear");

        return List.of(
                readRequirement(firstYear.path("computerScience")),
                readRequirement(firstYear.path("mathematics")));
    }

    /**
     * Loads the named course groups and credit rules for Later Years.
     *
     * @param programId the program ID to look up
     * @return the eligibility rules, alternatives, and credit requirements
     * @throws IOException if the bundled catalog cannot be opened or read
     */
    public LaterYearRequirements loadLaterYearRequirements(String programId) throws IOException {
        JsonNode laterYears = readProgramRequirements(programId).path("laterYears");
        JsonNode groups = laterYears.path("groups");
        JsonNode credits = laterYears.path("credits");
        if (!groups.isObject() || groups.isEmpty()) {
            throw new IllegalArgumentException("Missing later-year groups for program: " + programId);
        }
        if (!credits.isNumber() || !Double.isFinite(credits.asDouble()) || credits.asDouble() <= 0.0) {
            throw new IllegalArgumentException("Invalid later-year credit target for program: " + programId);
        }

        Map<String, LaterYearRequirements.CourseGroup> definitions = new HashMap<>();
        groups.fields().forEachRemaining(group ->
                definitions.put(group.getKey(), readCourseGroup(group.getValue())));
        return new LaterYearRequirements(definitions, credits.asDouble(),
                readCreditConstraints(laterYears.path("creditConstraints"), programId),
                readStringSet(laterYears.path("integrativeActivity").path("oneOfSelectedCourses")));
    }

    private static LaterYearRequirements.CourseGroup readCourseGroup(JsonNode group) {
        JsonNode courseLevels = group.path("courseLevels");
        List<CourseLevelRule> levelRules = new ArrayList<>();
        if (courseLevels.isObject()) {
            levelRules.add(readCourseLevelRule(courseLevels));
        } else if (courseLevels.isArray()) {
            for (JsonNode levelRule : courseLevels) {
                levelRules.add(readCourseLevelRule(levelRule));
            }
        } else if (!courseLevels.isMissingNode()) {
            throw new IllegalArgumentException("Invalid course-level rules: " + courseLevels);
        }

        List<CourseCompletionRequirement> alternatives = new ArrayList<>();
        for (JsonNode alternative : group.path("alternatives")) {
            alternatives.add(readRequirement(alternative));
        }

        return new LaterYearRequirements.CourseGroup(
                readStringSet(group.path("courses")), levelRules, alternatives,
                group.path("excludeGroup").asText(""));
    }

    private static CourseLevelRule readCourseLevelRule(JsonNode rule) {
        if (!rule.path("subject").isTextual() || !rule.path("levels").isArray()) {
            throw new IllegalArgumentException("Invalid course-level rule: " + rule);
        }
        return new CourseLevelRule(rule.path("subject").asText(),
                readIntegerSet(rule.path("levels")), readStringSet(rule.path("exclude")));
    }

    public List<CreditConstraint> loadLaterYearCreditConstraints(String programId)
            throws IOException {
        return readCreditConstraints(readProgramRequirements(programId)
                .path("laterYears")
                .path("creditConstraints"), programId);
    }

    private static List<CreditConstraint> readCreditConstraints(JsonNode constraints, String programId) {
        if (!constraints.isArray()) {
            throw new IllegalArgumentException(
                    "Missing later-year credit constraints for program: " + programId);
        }

        List<CreditConstraint> result = new ArrayList<>();
        for (JsonNode constraint : constraints) {
            result.add(new CreditConstraint(
                    readStringSet(constraint.path("groups")),
                    readStringSet(constraint.path("courses")),
                    readIntegerSet(constraint.path("levels")),
                    constraint.path("subject").asText(""),
                    constraint.path("minCredits").asDouble(0.0),
                    constraint.path("maxCredits").asDouble(Double.POSITIVE_INFINITY)));
        }

        return List.copyOf(result);
    }

    private static Set<Integer> readIntegerSet(JsonNode entries) {
        Set<Integer> values = new HashSet<>();
        for (JsonNode entry : entries) {
            values.add(entry.asInt());
        }
        return values;
    }

    private static Set<String> readStringSet(JsonNode entries) {
        Set<String> values = new HashSet<>();
        for (JsonNode entry : entries) {
            values.add(entry.asText());
        }
        return values;
    }

    private static JsonNode readSecondYearAllOf(String programId) throws IOException {
        JsonNode allOf = readProgramRequirements(programId)
                .path("secondYear")
                .path("allOf");

        if (!allOf.isArray()) {
            throw new IllegalArgumentException(
                    "Missing second-year requirements for program: " + programId);
        }
        return allOf;
    }

    private static JsonNode readProgramRequirements(String programId) throws IOException {
        try (InputStream input =
                     ProgramRequirementsLoader.class.getResourceAsStream("/programs.json")) {
            if (input == null) {
                throw new IOException("Could not find /programs.json on the classpath");
            }

            JsonNode root = new ObjectMapper().readTree(input);
            for (JsonNode programNode : root.path("programs")) {
                if (programId.equals(programNode.path("programId").asText())) {
                    return programNode.path("requirements");
                }
            }
        }

        throw new IllegalArgumentException("Program not found: " + programId);
    }

    private static CourseCompletionRequirement readRequirement(JsonNode entry) {
        if (entry.isTextual()) {
            return new CourseCompletionRequirement(entry.asText());
        }
        if (entry.has("allOf")) {
            return CourseCompletionRequirement.allOf(readChildren(entry.path("allOf")));
        }
        if ("anyOf".equals(entry.path("type").asText())) {
            return CourseCompletionRequirement.anyOfRequirements(readChildren(entry.path("options")));
        }

        throw new IllegalArgumentException("Unsupported requirement: " + entry);
    }

    private static List<CourseCompletionRequirement> readChildren(JsonNode entries) {
        if (!entries.isArray() || entries.isEmpty()) {
            throw new IllegalArgumentException("Expected a nonempty requirement array: " + entries);
        }

        List<CourseCompletionRequirement> children = new ArrayList<>();
        for (JsonNode entry : entries) {
            children.add(readRequirement(entry));
        }
        return children;
    }
}
