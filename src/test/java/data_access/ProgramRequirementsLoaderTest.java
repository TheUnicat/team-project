package data_access;

import entity.Requirement;
import org.junit.Test;

import java.io.IOException;

import static org.junit.Assert.assertEquals;

public class ProgramRequirementsLoaderTest {
    @Test
    public void loadsCsc207FromComputerScienceMajorRequirements() throws IOException {
        ProgramRequirementsLoader loader = new ProgramRequirementsLoader();
        Requirement requirement =
                loader.loadSecondYearCourseRequirement("ASMAJ1689", "CSC207H1");

        assertEquals("CSC207H1", requirement.getCourseId());
    }
}
