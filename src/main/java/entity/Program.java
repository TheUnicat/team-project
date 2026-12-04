package entity;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * An academic program and its completion requirements.
 */
public class Program {
    private final String programId;
    private final String name;
    private final ProgramType type;
    private final List<CourseCompletionRequirement> requirements;
    private final List<CourseCompletionRequirement> firstYearRequirements;
    private final LaterYearRequirements laterYearRequirements;

    /**
     * Creates an academic program with the given requirements.
     *
     * @param programId the unique ID of the program
     * @param name the name of the program
     * @param type the type of the program
     * @param requirements the requirements for completing the program
     */
    public Program(String programId, String name, ProgramType type,
                   List<CourseCompletionRequirement> requirements) {
        this(programId, name, type, requirements, null);
    }

    public Program(String programId, String name, ProgramType type,
                   List<CourseCompletionRequirement> requirements,
                   LaterYearRequirements laterYearRequirements) {
        this(programId, name, type, List.of(), requirements, laterYearRequirements);
    }

    public Program(String programId, String name, ProgramType type,
                   List<CourseCompletionRequirement> firstYearRequirements,
                   List<CourseCompletionRequirement> requirements,
                   LaterYearRequirements laterYearRequirements) {
        this.programId = programId;
        this.name = name;
        this.type = type;
        this.requirements = new ArrayList<>(requirements);
        this.firstYearRequirements = List.copyOf(firstYearRequirements);
        this.laterYearRequirements = laterYearRequirements;
    }

    /** @return the program ID */
    public String getProgramId() {
        return programId;
    }

    /** @return the program name */
    public String getName() {
        return name;
    }

    /** @return the program type */
    public ProgramType getType() {
        return type;
    }

    /** @return a copy of the program's requirements */
    public List<CourseCompletionRequirement> getRequirements() {
        return new ArrayList<>(requirements);
    }

    public Optional<LaterYearRequirements> getLaterYearRequirements() {
        return Optional.ofNullable(laterYearRequirements);
    }

    public List<CourseCompletionRequirement> getFirstYearRequirements() {
        return firstYearRequirements;
    }
}
