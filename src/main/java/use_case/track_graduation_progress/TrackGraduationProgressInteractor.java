package use_case.track_graduation_progress;

import entity.Course;
import entity.CourseLevelRule;
import entity.CreditConstraint;
import entity.Degree;
import entity.LaterYearRequirements;
import entity.Program;
import entity.CourseCompletionRequirement;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.HashSet;
import java.util.stream.Collectors;

/**
 * Evaluates graduation progress for the selected degree and programs.
 */
public class TrackGraduationProgressInteractor
        implements TrackGraduationProgressInputBoundary {

    private final TrackGraduationProgressDataAccessInterface dataAccess;
    private final TrackGraduationProgressOutputBoundary presenter;

    public TrackGraduationProgressInteractor(
            TrackGraduationProgressDataAccessInterface dataAccess,
            TrackGraduationProgressOutputBoundary presenter) {
        this.dataAccess = dataAccess;
        this.presenter = presenter;
    }

    @Override
    public void execute(TrackGraduationProgressInputData inputData) {
        Set<String> completedCourseIds = dataAccess.getCompletedCourseIds();
        Set<String> plannedCourseIds = dataAccess.getPlannedCourseIds();

        String degreeId = inputData.getDegreeId();
        Optional<List<CourseCompletionRequirement>> degreeRequirements =
                dataAccess.findDegreeById(degreeId).map(Degree::getRequirements);
        GraduationTargetProgress degreeProgress = evaluateTarget(
                degreeId, degreeRequirements, completedCourseIds, plannedCourseIds);

        List<GraduationTargetProgress> programProgress = new ArrayList<>();
        Map<String, Optional<Course>> courseDetails = new HashMap<>();
        for (String programId : inputData.getProgramIds()) { //Evaluate each program and present the reusult
            Optional<Program> program = dataAccess.findProgramById(programId);
            GraduationTargetProgress progress = evaluateTarget(
                    programId, program.map(Program::getRequirements), completedCourseIds, plannedCourseIds);
            Optional<LaterYearRequirements> laterYearRequirements =
                    program.flatMap(Program::getLaterYearRequirements);
            Optional<GraduationTargetProgress.LaterYearsProgress> laterYearsProgress = laterYearRequirements
                    .map(rules -> evaluateLaterYears(rules, completedCourseIds, plannedCourseIds, courseDetails));
            GraduationTargetProgress firstYearProgress = evaluateTarget(
                    programId, program.map(Program::getFirstYearRequirements), completedCourseIds, plannedCourseIds);
            programProgress.add(new GraduationTargetProgress(
                    programId, progress.areRequirementsAvailable(), progress.getRequirements(),
                    firstYearProgress.getRequirements(), laterYearsProgress,
                    laterYearRequirements.map(TrackGraduationProgressInteractor::toLaterYearRulesOutput)));
        }

        TrackGraduationProgressOutputData outputData =
                new TrackGraduationProgressOutputData(degreeProgress, programProgress);
        presenter.prepareSuccessView(outputData);
    }

    private GraduationTargetProgress.LaterYearsProgress evaluateLaterYears(
            LaterYearRequirements rules,
            Set<String> completedCourseIds,
            Set<String> plannedCourseIds,
            Map<String, Optional<Course>> courseDetails) {
        List<Course> completed = findKnownCourses(completedCourseIds, courseDetails);
        double completedCredits = rules.countableCredits(completed);
        if (completedCredits == rules.getRequiredCredits()) {
            return new GraduationTargetProgress.LaterYearsProgress(
                    RequirementProgress.Status.SATISFIED, completedCredits, false);
        }

        Set<String> plannedOnlyIds = new HashSet<>(plannedCourseIds);
        plannedOnlyIds.removeAll(completedCourseIds);
        List<Course> completedOrPlanned = new ArrayList<>(completed);
        completedOrPlanned.addAll(findKnownCourses(plannedOnlyIds, courseDetails));
        double credits = completedOrPlanned.size() > completed.size()
                ? rules.countableCredits(completedOrPlanned) : completedCredits;
        RequirementProgress.Status status = RequirementProgress.Status.MISSING;
        if (credits == rules.getRequiredCredits()) {
            status = RequirementProgress.Status.EXPECTED;
        } else if (completedOrPlanned.size() < completedCourseIds.size() + plannedOnlyIds.size()) {
            status = RequirementProgress.Status.NEEDS_REVIEW;
        }
        return new GraduationTargetProgress.LaterYearsProgress(status, credits, credits > completedCredits);
    }

    private List<Course> findKnownCourses(
            Set<String> courseIds, Map<String, Optional<Course>> courseDetails) {
        List<Course> courses = new ArrayList<>();
        for (String courseId : courseIds) {
            courseDetails.computeIfAbsent(courseId, dataAccess::findCourseById).ifPresent(courses::add);
        }
        return courses;
    }

    private GraduationTargetProgress evaluateTarget(
            String targetId,
            Optional<List<CourseCompletionRequirement>> requirements,
            Set<String> completedCourseIds,
            Set<String> plannedCourseIds) {
        if (requirements.isEmpty()) {
            return new GraduationTargetProgress(targetId, false, List.of());
        }
        Set<String> completedOrPlannedCourseIds = new HashSet<>(completedCourseIds);
        completedOrPlannedCourseIds.addAll(plannedCourseIds);
        List<RequirementProgress> results = new ArrayList<>();
        for (CourseCompletionRequirement requirement : requirements.get()) {
            RequirementProgress.Status status;

            if (isMetBy(requirement, completedCourseIds)) {
                status = RequirementProgress.Status.SATISFIED;
            } else if (isMetBy(requirement, completedOrPlannedCourseIds)) {
                status = RequirementProgress.Status.EXPECTED;
            } else {
                status = RequirementProgress.Status.MISSING;
            }

            results.add(new RequirementProgress(toCourseRuleOutput(requirement), status));
        }

        return new GraduationTargetProgress(targetId, true, results);
    }

    private static CourseRuleOutput toCourseRuleOutput(CourseCompletionRequirement rule) {
        switch (rule.getType()) {
            case COURSE:
                return new CourseRuleOutput(CourseRuleOutput.Type.COURSE, rule.getCourseId(), List.of());
            case ALL_OF:
                return new CourseRuleOutput(CourseRuleOutput.Type.ALL_OF, null, toCourseRuleOutputs(rule.getChildren()));
            case ANY_OF:
                return new CourseRuleOutput(CourseRuleOutput.Type.ANY_OF, null, toCourseRuleOutputs(rule.getChildren()));
            default:
                throw new IllegalStateException("Unknown requirement type: " + rule.getType());
        }
    }

    private static List<CourseRuleOutput> toCourseRuleOutputs(List<CourseCompletionRequirement> rules) {
        return rules.stream().map(TrackGraduationProgressInteractor::toCourseRuleOutput)
                .collect(Collectors.toList());
    }

    private static LaterYearRulesOutput toLaterYearRulesOutput(LaterYearRequirements rules) {
        List<LaterYearRulesOutput.Group> groups = new ArrayList<>();
        for (String groupId : rules.getGroupIds()) {
            LaterYearRequirements.CourseGroup group = rules.getGroup(groupId);
            List<LaterYearRulesOutput.LevelRule> levelRules = new ArrayList<>();
            for (CourseLevelRule rule : group.getLevelRules()) {
                levelRules.add(new LaterYearRulesOutput.LevelRule(
                        rule.getSubject(), rule.getLevels(), rule.getExcludedCourseIds()));
            }
            groups.add(new LaterYearRulesOutput.Group(
                    groupId, group.getCourseIds(), levelRules,
                    toCourseRuleOutputs(rules.getGroupAlternatives(groupId)), group.getExcludedGroupId()));
        }

        List<LaterYearRulesOutput.CreditLimit> limits = new ArrayList<>();
        for (CreditConstraint constraint : rules.getCreditConstraints()) {
            limits.add(new LaterYearRulesOutput.CreditLimit(
                    constraint.getGroups(), constraint.getCourseIds(), constraint.getLevels(),
                    constraint.getSubject(), constraint.getMinCredits(), constraint.getMaxCredits()));
        }
        return new LaterYearRulesOutput(rules.getRequiredCredits(), groups, limits, rules.getIntegrativeCourseIds());
    }

    private static boolean isMetBy(CourseCompletionRequirement requirement, Set<String> courseIds) {
        switch (requirement.getType()) {
            case COURSE:
                return courseIds.contains(requirement.getCourseId());
            case ALL_OF:
                return requirement.getChildren().stream()
                        .allMatch(child -> isMetBy(child, courseIds));
            case ANY_OF:
                return requirement.getChildren().stream()
                        .anyMatch(child -> isMetBy(child, courseIds));
            default:
                throw new IllegalStateException(
                        "Unknown requirement type: " + requirement.getType());
        }
    }
}
