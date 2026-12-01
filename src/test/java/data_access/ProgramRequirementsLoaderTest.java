package data_access;

import entity.Course;
import entity.CourseLevelRule;
import entity.CreditConstraint;
import entity.CourseCompletionRequirement;
import entity.LaterYearRequirements;
import org.junit.Test;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class ProgramRequirementsLoaderTest {
    @Test
    public void loadsCsc207FromComputerScienceMajorRequirements() throws IOException {
        ProgramRequirementsLoader loader = new ProgramRequirementsLoader();
        CourseCompletionRequirement requirement =
                loader.loadSecondYearCourseRequirement("ASMAJ1689", "CSC207H1");

        assertEquals(List.of("CSC207H1"), requirement.getCourseOptions());
    }

    @Test
    public void loadsLaterYearGroupAAndBEligibility() throws IOException {
        LaterYearRequirements rules = new ProgramRequirementsLoader()
                .loadLaterYearRequirements("ASMAJ1689");

        assertEquals(Set.of("A", "B", "C"), rules.getGroupIds());
        assertTrue(rules.isEligibleForGroup("A", new Course("CSC209H1", 2, false, 0.5)));
        assertTrue(rules.isEligibleForGroup("A", new Course("CSC301H1", 3, false, 0.5)));

        Course groupBCourse = new Course("CSC490H1", 4, false, 0.5);
        assertTrue(rules.isEligibleForGroup("B", groupBCourse));
        assertFalse(rules.isEligibleForGroup("A", groupBCourse));

        assertTrue(rules.isEligibleForGroup("C", new Course("ECE419H1", 4, false, 0.5)));
        assertTrue(rules.isEligibleForGroup("C", new Course("STA410H1", 4, false, 0.5)));
        assertFalse(rules.isEligibleForGroup("C", new Course("MAT390H1", 3, false, 0.5)));
        assertEquals(3, rules.getGroupAlternatives("C").size());
        assertEquals(CourseCompletionRequirement.Type.ALL_OF,
                rules.getGroupAlternatives("C").get(1).getChildren().get(0).getType());
    }

    @Test
    public void findsOnlyCompleteLaterYearCourseAlternatives() throws IOException {
        LaterYearRequirements rules = new ProgramRequirementsLoader()
                .loadLaterYearRequirements("ASMAJ1689");
        CourseCompletionRequirement mathAlternatives = rules.getGroupAlternatives("C").get(1);

        assertEquals(List.of(), mathAlternatives.findMatchingCourseSets(Set.of("MAT235H1")));
        assertEquals(List.of(Set.of("MAT237Y1")),
                mathAlternatives.findMatchingCourseSets(Set.of("MAT235H1", "MAT237Y1")));
        assertEquals(List.of(Set.of("MAT235H1", "MAT236H1"), Set.of("MAT237Y1")),
                mathAlternatives.findMatchingCourseSets(Set.of("MAT235H1", "MAT236H1", "MAT237Y1")));
    }

    @Test
    public void countsOnlyOneCompleteMathOptionInGroupSelection() throws IOException {
        LaterYearRequirements rules = new ProgramRequirementsLoader()
                .loadLaterYearRequirements("ASMAJ1689");
        Course firstHalf = new Course("MAT235H1", 2, false, 0.5);
        Course secondHalf = new Course("MAT236H1", 2, false, 0.5);
        Course fullYear = new Course("MAT237Y1", 2, true, 1.0);

        assertFalse(rules.acceptsGroupSelection("C", List.of(firstHalf)));
        assertTrue(rules.acceptsGroupSelection("C", List.of(firstHalf, secondHalf)));
        assertTrue(rules.acceptsGroupSelection("C", List.of(fullYear)));
        assertFalse(rules.acceptsGroupSelection("C", List.of(firstHalf, secondHalf, fullYear)));
    }

    @Test
    public void determinesEligibilityForCustomGroupIds() {
        LaterYearRequirements rules = new LaterYearRequirements(Map.of(
                "electives", new LaterYearRequirements.CourseGroup(
                        Set.of(), List.of(new CourseLevelRule("CSC", Set.of(400), Set.of())),
                        List.of(), "projects"),
                "projects", new LaterYearRequirements.CourseGroup(
                        Set.of("CSC490H1"), List.of(), List.of(), "")), 0.5, List.of(), Set.of());

        Course project = new Course("CSC490H1", 4, false, 0.5);
        assertTrue(rules.isEligibleForGroup("projects", project));
        assertFalse(rules.isEligibleForGroup("electives", project));
        assertTrue(rules.isEligibleForGroup("electives", new Course("CSC404H1", 4, false, 0.5)));
    }

    @Test
    public void loadsLaterYearCreditConstraints() throws IOException {
        List<CreditConstraint> constraints = new ProgramRequirementsLoader()
                .loadLaterYearCreditConstraints("ASMAJ1689");

        assertEquals(8, constraints.size());

        CreditConstraint upperLevelMinimum = constraints.get(1);
        assertEquals(Set.of("A", "B"), upperLevelMinimum.getGroups());
        assertEquals("CSC", upperLevelMinimum.getSubject());
        assertEquals(Set.of(400), upperLevelMinimum.getLevels());
        assertEquals(0.5, upperLevelMinimum.getMinCredits(), 0.0);
        assertEquals(Double.POSITIVE_INFINITY, upperLevelMinimum.getMaxCredits(), 0.0);

        CreditConstraint coursePairCap = constraints.get(5);
        assertEquals(Set.of("CSC311H1", "STA314H1"), coursePairCap.getCourseIds());
        assertEquals(Set.of(), coursePairCap.getGroups());
        assertEquals(0.0, coursePairCap.getMinCredits(), 0.0);
        assertEquals(0.5, coursePairCap.getMaxCredits(), 0.0);
    }

    @Test
    public void checksCreditBoundsAgainstSelectedCourses() throws IOException {
        List<CreditConstraint> constraints = new ProgramRequirementsLoader()
                .loadLaterYearCreditConstraints("ASMAJ1689");
        CreditConstraint upperLevelMinimum = constraints.get(1);
        CreditConstraint coursePairCap = constraints.get(5);

        Course csc404 = new Course("CSC404H1", 4, false, 0.5);
        Course csc311 = new Course("CSC311H1", 3, false, 0.5);
        Course sta314 = new Course("STA314H1", 3, false, 0.5);
        Map<Course, String> withinCap = Map.of(csc404, "A", csc311, "A");
        Map<Course, String> exceedsCap = Map.of(csc404, "A", csc311, "A", sta314, "C");

        assertTrue(upperLevelMinimum.isMetBy(withinCap));
        assertFalse(upperLevelMinimum.isMetBy(Map.of(csc311, "A")));
        assertTrue(coursePairCap.isMetBy(withinCap));
        assertTrue(upperLevelMinimum.isMetBy(exceedsCap));
        assertFalse(coursePairCap.isMetBy(exceedsCap));
    }

    @Test
    public void checksCreditTargetAndConstraintsAgainstTheSameSelection() throws IOException {
        LaterYearRequirements rules = new ProgramRequirementsLoader()
                .loadLaterYearRequirements("ASMAJ1689");
        Course csc404 = new Course("CSC404H1", 4, false, 0.5);
        Course csc301 = new Course("CSC301H1", 3, false, 0.5);
        Course csc311 = new Course("CSC311H1", 3, false, 0.5);
        Course csc309 = new Course("CSC309H1", 3, false, 0.5);
        Course csc209 = new Course("CSC209H1", 2, false, 0.5);
        Course sta410 = new Course("STA410H1", 4, false, 0.5);
        Course sta314 = new Course("STA314H1", 3, false, 0.5);

        assertTrue(rules.meetsCreditRequirements(Map.of(
                csc404, "A", csc301, "A", csc311, "A", csc309, "A", csc209, "A", sta410, "C")));
        assertFalse(rules.meetsCreditRequirements(Map.of(
                csc404, "A", csc301, "A", csc311, "A", csc309, "A", csc209, "A")));
        assertFalse(rules.meetsCreditRequirements(Map.of(
                csc404, "A", csc301, "A", csc311, "A", csc309, "A", csc209, "A", sta314, "C")));
    }

    @Test
    public void checksIntegrativeActivityAmongSelectedCourses() throws IOException {
        LaterYearRequirements rules = new ProgramRequirementsLoader()
                .loadLaterYearRequirements("ASMAJ1689");
        Course integrativeCourse = new Course("CSC301H1", 3, false, 0.5);
        Course otherCourse = new Course("CSC309H1", 3, false, 0.5);

        assertFalse(rules.includesIntegrativeActivityCourse(Map.of(otherCourse, "A")));
        assertTrue(rules.includesIntegrativeActivityCourse(
                Map.of(otherCourse, "A", integrativeCourse, "A")));
    }

    @Test
    public void validatesGroupsCreditsAndActivityInOneSelection() throws IOException {
        LaterYearRequirements rules = new ProgramRequirementsLoader()
                .loadLaterYearRequirements("ASMAJ1689");
        Course integrativeCourse = new Course("CSC301H1", 3, false, 0.5);
        Course csc400 = new Course("CSC412H1", 4, false, 0.5);
        Course csc311 = new Course("CSC311H1", 3, false, 0.5);
        Course csc309 = new Course("CSC309H1", 3, false, 0.5);
        Course mat235 = new Course("MAT235H1", 2, false, 0.5);
        Course mat236 = new Course("MAT236H1", 2, false, 0.5);

        assertTrue(rules.acceptsSelection(Map.of(
                integrativeCourse, "A", csc400, "A", csc311, "A",
                csc309, "A", mat235, "C", mat236, "C")));

        Map<Course, String> invalidAssignment = Map.of(
                integrativeCourse, "A", csc400, "A", csc311, "A",
                csc309, "A", mat235, "C", mat236, "B");
        assertTrue(rules.meetsCreditAndActivityRequirements(invalidAssignment));
        assertFalse(rules.acceptsSelection(invalidAssignment));

        Course replacement = new Course("CSC300H1", 3, false, 0.5);
        Map<Course, String> withoutActivity = Map.of(
                replacement, "A", csc400, "A", csc311, "A",
                csc309, "A", mat235, "C", mat236, "C");
        assertTrue(rules.meetsCreditRequirements(withoutActivity));
        assertFalse(rules.acceptsSelection(withoutActivity));
    }

    @Test
    public void findsValidSelectionWithinLargerCoursePool() throws IOException {
        LaterYearRequirements rules = new ProgramRequirementsLoader()
                .loadLaterYearRequirements("ASMAJ1689");
        Course csc301 = new Course("CSC301H1", 3, false, 0.5);
        Course csc412 = new Course("CSC412H1", 4, false, 0.5);
        Course csc311 = new Course("CSC311H1", 3, false, 0.5);
        Course sta314 = new Course("STA314H1", 3, false, 0.5);
        Course csc309 = new Course("CSC309H1", 3, false, 0.5);
        Course mat235 = new Course("MAT235H1", 2, false, 0.5);
        Course mat236 = new Course("MAT236H1", 2, false, 0.5);

        assertTrue(rules.hasValidSelection(List.of(
                csc301, csc412, csc311, sta314, csc309, mat235, mat236)));
        assertFalse(rules.hasValidSelection(List.of(
                csc301, csc412, csc311, sta314, csc309, mat235)));
        assertEquals(2.0, rules.countableCredits(List.of(
                csc301, csc412, csc311, sta314, csc309, mat235)), 0.0);
    }
}
