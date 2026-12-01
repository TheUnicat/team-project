package entity;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Holds the course groups and credit rules for the Later Years section of a program.
 */
public class LaterYearRequirements {
    private final Map<String, CourseGroup> groups;
    private final double requiredCredits;
    private final List<CreditConstraint> creditConstraints;
    private final Set<String> integrativeCourseIds;

    public LaterYearRequirements(
            Map<String, CourseGroup> groups,
            double requiredCredits,
            List<CreditConstraint> creditConstraints,
            Set<String> integrativeCourseIds) {
        this.groups = Map.copyOf(groups);
        this.requiredCredits = requiredCredits;
        this.creditConstraints = List.copyOf(creditConstraints);
        this.integrativeCourseIds = Set.copyOf(integrativeCourseIds);
        for (String groupId : this.groups.keySet()) {
            validateExclusions(groupId);
        }
    }

    public Set<String> getGroupIds() {
        return groups.keySet();
    }

    public double getRequiredCredits() {
        return requiredCredits;
    }

    public List<CreditConstraint> getCreditConstraints() {
        return creditConstraints;
    }

    public Set<String> getIntegrativeCourseIds() {
        return integrativeCourseIds;
    }

    /**
     * Checks whether the selection includes an integrative activity course.
     */
    public boolean includesIntegrativeActivityCourse(Map<Course, String> selection) {
        return selection.keySet().stream()
                .map(Course::getCourseId)
                .anyMatch(integrativeCourseIds::contains);
    }

    /**
     * Checks the credit total and all credit constraints for the same selection.
     *
     * @param selection courses with eligible group assignments and unique course IDs
     * @return whether the selection meets the Later Years credit rules
     */
    public boolean meetsCreditRequirements(Map<Course, String> selection) {
        double totalCredits = selection.keySet().stream().mapToDouble(Course::getCredits).sum();
        return totalCredits == requiredCredits
                && creditConstraints.stream().allMatch(constraint -> constraint.isMetBy(selection));
    }

    /**
     * Checks the credit rules and course-based integrative activity
     * for a selection with valid group assignments.
     *
     * @param selection courses with eligible group assignments and unique course IDs
     * @return whether the same selection satisfies both checks
     */
    public boolean meetsCreditAndActivityRequirements(Map<Course, String> selection) {
        return meetsCreditRequirements(selection)
                && includesIntegrativeActivityCourse(selection);
    }

    /**
     * Validates one selection for the course-based Later Years route.
     *
     * @param selection the selected courses and their assigned groups
     * @return whether the same selection meets group, credit, and activity rules
     */
    public boolean acceptsSelection(Map<Course, String> selection) {
        return hasValidGroupAssignments(selection) && meetsCreditAndActivityRequirements(selection);
    }

    private boolean hasValidGroupAssignments(Map<Course, String> selection) {
        Set<String> selectedIds = new HashSet<>();
        Map<String, List<Course>> coursesByGroup = new HashMap<>();
        for (Map.Entry<Course, String> entry : selection.entrySet()) {
            Course course = entry.getKey();
            String groupId = entry.getValue();
            if (groupId == null || !groups.containsKey(groupId)
                    || !selectedIds.add(course.getCourseId())) {
                return false;
            }
            coursesByGroup.computeIfAbsent(groupId, ignored -> new ArrayList<>()).add(course);
        }

        return coursesByGroup.entrySet().stream()
                .allMatch(entry -> acceptsGroupSelection(entry.getKey(), entry.getValue()));
    }

    /**
     * Checks whether the available courses contain a valid course-based selection.
     *
     * @param availableCourses courses with positive credit weights and unique course IDs
     * @return whether one selection meets all course-based Later Years rules
     */
    public boolean hasValidSelection(List<Course> availableCourses) {
        return countableCredits(availableCourses) == requiredCredits;
    }

    /**
     * Finds the most credits that can count together. The full target is
     * awarded only when the selection meets every credit and activity rule.
     */
    public double countableCredits(List<Course> availableCourses) {
        Set<String> availableIds = new HashSet<>();
        for (Course course : availableCourses) {
            availableIds.add(course.getCourseId());
        }
        Map<String, Set<String>> alternativeIds = new HashMap<>();
        for (String groupId : groups.keySet()) {
            Set<String> ids = new HashSet<>();
            for (CourseCompletionRequirement alternative : getGroupAlternatives(groupId)) {
                for (Set<String> option : alternative.findMatchingCourseSets(availableIds)) {
                    ids.addAll(option);
                }
            }
            alternativeIds.put(groupId, ids);
        }
        return searchSelections(availableCourses, alternativeIds, 0, 0.0, new HashMap<>(), 0.0);
    }

    private double searchSelections(
            List<Course> courses,
            Map<String, Set<String>> alternativeIds,
            int index,
            double selectedCredits,
            Map<Course, String> selection,
            double best) {
        if (selectedCredits == requiredCredits) {
            return acceptsSelection(selection) ? requiredCredits : best;
        }
        if (selectedCredits > requiredCredits || index == courses.size()) {
            return best;
        }

        Course course = courses.get(index);
        for (String groupId : groups.keySet()) {
            if (!isEligibleForGroup(groupId, course)
                    && !alternativeIds.get(groupId).contains(course.getCourseId())) {
                continue;
            }
            selection.put(course, groupId);
            if (creditConstraints.stream().allMatch(rule -> rule.isWithinMaximum(selection))) {
                double credits = selectedCredits + course.getCredits();
                if (credits > best && credits < requiredCredits && hasValidGroupAssignments(selection)) {
                    best = credits;
                }
                best = searchSelections(courses, alternativeIds, index + 1, credits, selection, best);
            }
            selection.remove(course);
            if (best == requiredCredits) {
                return best;
            }
        }

        return searchSelections(courses, alternativeIds, index + 1, selectedCredits, selection, best);
    }

    /**
     * Checks explicit course IDs and level rules for a single course.
     * Group alternatives are evaluated separately against a course selection.
     */
    public boolean isEligibleForGroup(String groupId, Course course) {
        CourseGroup group = getGroup(groupId);
        boolean matches = group.courseIds.contains(course.getCourseId())
                || group.levelRules.stream().anyMatch(rule -> rule.matches(course));
        return matches && (group.excludedGroupId.isEmpty()
                || !isEligibleForGroup(group.excludedGroupId, course));
    }

    public List<CourseCompletionRequirement> getGroupAlternatives(String groupId) {
        return getGroup(groupId).alternatives;
    }

    /**
     * Checks whether every course assigned to a group is eligible on its own
     * or is covered by a complete alternative in the selection.
     */
    public boolean acceptsGroupSelection(String groupId, Collection<Course> courses) {
        Set<String> selectedIds = new HashSet<>();
        Set<String> uncoveredIds = new HashSet<>();

        for (Course course : courses) {
            String courseId = course.getCourseId();
            selectedIds.add(courseId);
            if (!isEligibleForGroup(groupId, course)) {
                uncoveredIds.add(courseId);
            }
        }

        return coversWithAlternatives(
                getGroupAlternatives(groupId), 0, selectedIds, uncoveredIds);
    }

    private static boolean coversWithAlternatives(
            List<CourseCompletionRequirement> alternatives,
            int index,
            Set<String> selectedIds,
            Set<String> uncoveredIds) {
        if (uncoveredIds.isEmpty()) {
            return true;
        }
        if (index == alternatives.size()) {
            return false;
        }

        for (Set<String> option : alternatives.get(index).findMatchingCourseSets(selectedIds)) {
            Set<String> remaining = new HashSet<>(uncoveredIds);
            remaining.removeAll(option);
            if (coversWithAlternatives(alternatives, index + 1, selectedIds, remaining)) {
                return true;
            }
        }

        return coversWithAlternatives(alternatives, index + 1, selectedIds, uncoveredIds);
    }

    public CourseGroup getGroup(String groupId) {
        CourseGroup group = groups.get(groupId);
        if (group == null) {
            throw new IllegalArgumentException("Unknown later-year group: " + groupId);
        }
        return group;
    }

    private void validateExclusions(String groupId) {
        Set<String> visited = new HashSet<>();
        String current = groupId;
        while (!current.isEmpty()) {
            if (!visited.add(current)) {
                throw new IllegalArgumentException("Circular group exclusion: " + groupId);
            }
            current = getGroup(current).excludedGroupId;
        }
    }

    /**
     * The course eligibility rules and alternatives for one named group.
     */
    public static class CourseGroup {
        private final Set<String> courseIds;
        private final List<CourseLevelRule> levelRules;
        private final List<CourseCompletionRequirement> alternatives;
        private final String excludedGroupId;

        public CourseGroup(
                Set<String> courseIds,
                List<CourseLevelRule> levelRules,
                List<CourseCompletionRequirement> alternatives,
                String excludedGroupId) {
            this.courseIds = Set.copyOf(courseIds);
            this.levelRules = List.copyOf(levelRules);
            this.alternatives = List.copyOf(alternatives);
            this.excludedGroupId = excludedGroupId;
        }

        public Set<String> getCourseIds() {
            return courseIds;
        }

        public List<CourseLevelRule> getLevelRules() {
            return levelRules;
        }

        public String getExcludedGroupId() {
            return excludedGroupId;
        }
    }
}
