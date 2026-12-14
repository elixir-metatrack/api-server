package no.metatrack.server.project;

import io.quarkus.hibernate.orm.panache.PanacheEntityBase;
import io.quarkus.security.identity.SecurityIdentity;
import jakarta.ws.rs.BadRequestException;
import no.metatrack.server.auth.CurrentUser;
import no.metatrack.server.auth.UserService;
import no.metatrack.server.auth.keycloak.IdentityLookupService;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ProjectMetadataTest {
    private final IdentityLookupService identities = mock(IdentityLookupService.class);
    private final ProjectService service = new ProjectService(identities);
    private final UUID user = UUID.randomUUID();
    private static final String UIT = "https://ror.org/00wge5k78";

    ProjectMetadataTest() {
        service.identity = mock(SecurityIdentity.class);
        service.userService = mock(UserService.class);
        when(service.userService.requireCurrentUser())
                .thenReturn(new CurrentUser(user.toString(), "user", Set.of(), null, null, null));
    }

    @Test
    void newProjectsRejectMissingBlankAndOversizedOrganization() {
        for (String organization : new String[]{null, "", " \t", "x".repeat(256)}) {
            assertThrows(BadRequestException.class, () -> service.createProject(
                    new CreateProjectRequest("project", null, organization, null, null, null), user.toString()));
        }
    }

    @Test
    void updatePersistsMetadataAndAllowsClearingOptionalText() {
        Project project = project();
        withProject(project, () -> {
            service.updateProject(1L, new UpdateProjectRequest(null, null, "Organization", null, "Detailed", "Notes"));
            assertEquals("Organization", project.dataOwningOrganization);
            assertEquals("Detailed", project.detailedDescription);
            assertEquals("Notes", project.comments);
            assertNotNull(project.modifiedOn);
            service.updateProject(1L, new UpdateProjectRequest(null, null, null, null, "", ""));
            assertEquals("", project.detailedDescription);
            assertEquals("", project.comments);
            assertEquals("Organization", project.dataOwningOrganization);
        });
    }

    @Test
    void omittedMetadataPreservesLegacyNullAndExistingText() {
        Project project = project();
        withProject(project, () -> service.updateProject(1L, new UpdateProjectRequest(null, null, null, null, null, null)));
        assertNull(project.dataOwningOrganization);
        assertEquals("Detailed", project.detailedDescription);
        assertEquals("Notes", project.comments);
    }

    @Test
    void organizationCannotBeClearedOrReplacedWithWhitespace() {
        Project project = project();
        project.dataOwningOrganization = "Organization";
        withProject(project, () -> {
            for (String organization : List.of("", "  ", "x".repeat(256))) {
                assertThrows(BadRequestException.class, () -> service.updateProject(1L,
                        new UpdateProjectRequest(null, null, organization, null, null, null)));
                assertEquals("Organization", project.dataOwningOrganization);
            }
        });
    }

    @Test
    void rorIdIsStoredWithTheOrganizationAndReturned() {
        Project project = project();
        withProject(project, () -> service.updateProject(1L, organizationUpdate("UiT The Arctic University of Norway", UIT)));
        assertEquals("UiT The Arctic University of Norway", project.dataOwningOrganization);
        assertEquals(UIT, project.dataOwningOrganizationRorId);
        assertEquals(UIT, service.toResponse(project).dataOwningOrganizationRorId());
    }

    @Test
    void rorIdIsDroppedWhenTheOrganizationIsRenamedWithoutOne() {
        Project project = project();
        project.dataOwningOrganization = "UiT The Arctic University of Norway";
        project.dataOwningOrganizationRorId = UIT;
        withProject(project, () -> {
            service.updateProject(1L, organizationUpdate("UiT The Arctic University of Norway", null));
            assertEquals(UIT, project.dataOwningOrganizationRorId);
            service.updateProject(1L, organizationUpdate(null, null));
            assertEquals(UIT, project.dataOwningOrganizationRorId);
            service.updateProject(1L, organizationUpdate("My lab at UiT", null));
            assertNull(project.dataOwningOrganizationRorId);
        });
    }

    @Test
    void emptyRorIdRemovesItAndKeepsTheOrganization() {
        Project project = project();
        project.dataOwningOrganization = "Organization";
        project.dataOwningOrganizationRorId = UIT;
        withProject(project, () -> service.updateProject(1L, organizationUpdate(null, "")));
        assertNull(project.dataOwningOrganizationRorId);
        assertEquals("Organization", project.dataOwningOrganization);
    }

    @Test
    void malformedRorIdIsRejectedWithoutChangingTheProject() {
        Project project = project();
        project.dataOwningOrganization = "Organization";
        withProject(project, () -> {
            for (String rorId : List.of("00wge5k78", "https://ror.org/", "https://ror.org/00wge5k7", "https://example.org/00wge5k78")) {
                assertThrows(BadRequestException.class,
                        () -> service.updateProject(1L, organizationUpdate("Other organization", rorId)));
                assertEquals("Organization", project.dataOwningOrganization);
                assertNull(project.dataOwningOrganizationRorId);
            }
        });
        assertThrows(BadRequestException.class, () -> service.createProject(
                new CreateProjectRequest("project", null, "Organization", "not-a-ror-id", null, null), user.toString()));
    }

    @Test
    void legacyParentRequiresAnExplicitOrganizationForNewSubProject() {
        withProject(project(), () -> assertThrows(BadRequestException.class,
                () -> service.createSubProject(1L, "child", null, List.of(), user.toString())));
    }

    @Test
    void blankSubProjectOverrideIsNotSilentlyReplacedByParentOrganization() {
        Project parent = project();
        parent.dataOwningOrganization = "Parent organization";
        withProject(parent, () -> assertThrows(BadRequestException.class, () -> service.createSubProject(1L,
                new CreateSubProjectRequest("child", null, List.of(), " ", null, null, null), user.toString())));
    }

    @Test
    void commentsAreHiddenFromAnonymousReadersAndNonMembers() {
        Project project = project();
        when(service.identity.isAnonymous()).thenReturn(true);
        assertNull(service.toResponse(project).comments());
        verifyNoInteractions(service.userService);
        when(service.identity.isAnonymous()).thenReturn(false);
        assertNull(service.toResponse(project).comments());
    }

    @Test
    void allProjectMembersCanReadCommentsAndOtherMetadata() {
        Project project = project();
        project.dataOwningOrganization = "Organization";
        ProjectMember member = new ProjectMember();
        member.memberId = user;
        member.role = ProjectRole.VIEWER;
        project.projectMembers.add(member);
        ProjectResponse response = service.toResponse(project);
        assertEquals("Organization", response.dataOwningOrganization());
        assertEquals("Detailed", response.detailedDescription());
        assertEquals("Notes", response.comments());
    }

    private UpdateProjectRequest organizationUpdate(String organization, String rorId) {
        return new UpdateProjectRequest(null, null, organization, rorId, null, null);
    }

    private Project project() {
        Project project = new Project();
        project.id = 1L;
        project.owner = user;
        project.detailedDescription = "Detailed";
        project.comments = "Notes";
        when(identities.username(user)).thenReturn(Optional.empty());
        return project;
    }

    private void withProject(Project project, Runnable action) {
        try (MockedStatic<PanacheEntityBase> persistence = mockStatic(PanacheEntityBase.class)) {
            persistence.when(() -> Project.findByIdOptional(1L)).thenReturn(Optional.of(project));
            action.run();
        }
    }
}