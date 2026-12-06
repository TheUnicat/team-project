package interface_adapter.track_graduation_progress;

import use_case.track_graduation_progress.CourseRuleOutput;
import use_case.track_graduation_progress.GraduationTargetProgress;
import use_case.track_graduation_progress.LaterYearRulesOutput;
import use_case.track_graduation_progress.RequirementProgress;
import use_case.track_graduation_progress.TrackGraduationProgressOutputBoundary;
import use_case.track_graduation_progress.TrackGraduationProgressOutputData;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.StringJoiner;
import java.util.TreeSet;
import java.util.stream.Collectors;

/**
 * Formats the selected program's requirement results for display.
 */
public class TrackGraduationProgressPresenter
        implements TrackGraduationProgressOutputBoundary {

    private final TrackGraduationProgressViewModel viewModel;
    private final String programId;

    public TrackGraduationProgressPresenter(
            TrackGraduationProgressViewModel viewModel, String programId) {
        this.viewModel = viewModel;
        this.programId = programId;
    }

    @Override
    public void prepareSuccessView(TrackGraduationProgressOutputData outputData) {
        for (GraduationTargetProgress program : outputData.getProgramProgress()) {
            if (programId.equals(program.getTargetId())
                    && program.areRequirementsAvailable()) {
                List<String> rows = new ArrayList<>();

                if (!program.getFirstYearRequirements().isEmpty()) {
                    rows.add("First Year");
                    addRequirementRows(rows, program.getFirstYearRequirements());
                    rows.add("");
                }
                rows.add("Second Year");
                addRequirementRows(rows, program.getRequirements());
                program.getLaterYearsProgress().ifPresent(progress ->
                        program.getLaterYearRules().ifPresent(rules -> {
                            rows.add("");
                            rows.add("Later Years");
                            String credits = progress.getCountableCredits() == 0.0
                                    ? "0" : Double.toString(progress.getCountableCredits());
                            String counter = "Credits — " + credits + "/" + rules.getRequiredCredits();
                            if (progress.getStatus() == RequirementProgress.Status.NEEDS_REVIEW) {
                                counter += " • Needs Review";
                            }
                            if (progress.includesPlannedCredits()) {
                                counter += " (includes planned courses)";
                            }
                            rows.add(counter);
                            addLaterYearRules(rows, rules);
                        }));

                viewModel.setRequirementRows(rows);
                return;
            }
        }

        viewModel.setRequirementRows(List.of("Requirements unavailable"));
    }

    private static void addLaterYearRules(List<String> rows, LaterYearRulesOutput rules) {
        List<LaterYearRulesOutput.Group> groups = new ArrayList<>(rules.getGroups());
        groups.sort(Comparator.comparing(LaterYearRulesOutput.Group::getId));
        String groupIds = groups.stream().map(LaterYearRulesOutput.Group::getId)
                .collect(Collectors.joining(", "));
        rows.add("Select " + rules.getRequiredCredits() + " credits from groups " + groupIds + ".");
        for (LaterYearRulesOutput.Group group : groups) {
            addGroupRows(rows, group);
        }
        rows.add("");
        rows.add("Credit limits");
        for (LaterYearRulesOutput.CreditLimit constraint : rules.getCreditConstraints()) {
            rows.add("• " + formatCreditConstraint(constraint));
        }
        if (!rules.getIntegrativeCourseIds().isEmpty()) {
            rows.add("• Integrative activity: include one of these courses in the selection: "
                    + String.join(", ", new TreeSet<>(rules.getIntegrativeCourseIds())) + ".");
        }
    }

    private static void addGroupRows(List<String> rows, LaterYearRulesOutput.Group group) {
        rows.add("");
        rows.add("Group " + group.getId());
        if (!group.getCourseIds().isEmpty()) {
            rows.add("• Listed courses: " + String.join(", ", new TreeSet<>(group.getCourseIds())));
        }
        for (LaterYearRulesOutput.LevelRule levelRule : group.getLevelRules()) {
            String text = "• " + formatLevels(levelRule.getLevels()) + " " + levelRule.getSubject() + " courses";
            if (!levelRule.getExcludedCourseIds().isEmpty()) {
                text += ", excluding " + String.join(", ", new TreeSet<>(levelRule.getExcludedCourseIds()));
            }
            rows.add(text);
        }
        for (CourseRuleOutput alternative : group.getAlternatives()) {
            rows.add("• Course options: " + formatRequirement(alternative));
        }
        if (!group.getExcludedGroupId().isEmpty()) {
            rows.add("• Excludes courses in Group " + group.getExcludedGroupId());
        }
    }

    private static String formatLevels(Set<Integer> levels) {
        return levels.stream().sorted().map(String::valueOf).collect(Collectors.joining("/")) + "-level";
    }

    private static String formatCreditConstraint(LaterYearRulesOutput.CreditLimit constraint) {
        List<String> filters = new ArrayList<>();
        if (!constraint.getGroups().isEmpty()) {
            filters.add("groups " + String.join("/", new TreeSet<>(constraint.getGroups())));
        }
        if (!constraint.getSubject().isEmpty()) {
            filters.add(constraint.getSubject());
        }
        if (!constraint.getLevels().isEmpty()) {
            filters.add(formatLevels(constraint.getLevels()));
        }
        if (!constraint.getCourseIds().isEmpty()) {
            filters.add(String.join("/", new TreeSet<>(constraint.getCourseIds())));
        }

        StringJoiner bounds = new StringJoiner(" and ");
        if (constraint.getMinCredits() > 0.0) {
            bounds.add("at least " + constraint.getMinCredits());
        }
        if (Double.isFinite(constraint.getMaxCredits())) {
            bounds.add("at most " + constraint.getMaxCredits());
        }
        String scope = filters.isEmpty() ? "all selected courses" : String.join(", ", filters);
        return bounds + " credits from " + scope + ".";
    }

    private static void addRequirementRows(List<String> rows, List<RequirementProgress> results) {
        for (RequirementProgress result : results) {
            rows.add(formatRequirement(result.getRequirement()) + " — " + toDisplayText(result.getStatus()));
        }
    }

    private static String formatRequirement(CourseRuleOutput requirement) {
        if (requirement.getType() == CourseRuleOutput.Type.COURSE) {
            return requirement.getCourseId();
        }

        String delimiter = requirement.getType() == CourseRuleOutput.Type.ALL_OF
                ? " and " : " or ";
        StringJoiner options = new StringJoiner(delimiter);
        for (CourseRuleOutput child : requirement.getChildren()) {
            String text = formatRequirement(child);
            options.add(child.getType() == CourseRuleOutput.Type.COURSE
                    ? text : "(" + text + ")");
        }
        return options.toString();
    }

    private static String toDisplayText(RequirementProgress.Status status) {
        switch (status) {
            case SATISFIED:
                return "Satisfied";
            case EXPECTED:
                return "Projected";
            case MISSING:
                return "Outstanding";
            case NEEDS_REVIEW:
                return "Needs Review";
            default:
                throw new IllegalArgumentException("Unexpected status: " + status);
        }
    }
}
