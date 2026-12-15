package no.metatrack.server.ena.readiness;

import jakarta.ws.rs.ForbiddenException;
import jakarta.ws.rs.NotFoundException;
import no.metatrack.server.project.Project;
import no.metatrack.server.project.ProjectRole;
import no.metatrack.server.project.ProjectRoleCheck;
import no.metatrack.server.sample.SampleService;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

class EnaReadinessControllerTest {
    @Test
    void readinessNeedsProjectMembership() {
        EnaReadinessController controller = new EnaReadinessController();
        controller.projectRoleCheck = mock(ProjectRoleCheck.class);
        controller.sampleService = mock(SampleService.class);

        try (MockedStatic<Project> projects = mockStatic(Project.class)) {
            projects.when(() -> Project.projectExists(1L)).thenReturn(true);
            assertThrows(ForbiddenException.class, () -> controller.checkProject(1L, "ERC000011"));
            assertThrows(NotFoundException.class, () -> controller.checkProject(2L, "ERC000011"));
        }
        verify(controller.projectRoleCheck).isAtLeast(1L, ProjectRole.VIEWER);
        verifyNoInteractions(controller.sampleService);
    }
}
