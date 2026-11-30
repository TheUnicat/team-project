package data_access;

import entity.Requirement;
import org.junit.Test;

import java.io.IOException;
import java.util.List;

import static org.junit.Assert.assertEquals;

public class ProgramRequirementsLoaderTest {
    @Test
    public void loadsCsc207FromComputerScienceMajorRequirements() throws IOException {
        ProgramRequirementsLoader loader = new ProgramRequirementsLoader();
        Requirement requirement =
                loader.loadSecondYearCourseRequirement("ASMAJ1689", "CSC207H1");

        assertEquals(List.of("CSC207H1"), requirement.getCourseOptions());
    }
}
