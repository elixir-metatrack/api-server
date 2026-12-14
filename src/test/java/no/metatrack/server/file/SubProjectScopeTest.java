package no.metatrack.server.file;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.quarkus.narayana.jta.QuarkusTransaction;
import io.quarkus.test.TestTransaction;
import io.quarkus.test.common.QuarkusTestResource;
import io.quarkus.test.junit.QuarkusMock;
import io.quarkus.test.junit.QuarkusTest;
import io.quarkus.test.junit.TestProfile;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.validation.Validator;
import jakarta.ws.rs.ForbiddenException;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.WebApplicationException;
import no.metatrack.server.assay.Assay;
import no.metatrack.server.assay.AssayService;
import no.metatrack.server.assay.CSVExperimentImportService;
import no.metatrack.server.assay.vocabulary.GlobalAssayVocabulary;
import no.metatrack.server.assay.vocabulary.GlobalAssayVocabularyTerm;
import no.metatrack.server.auth.CurrentUser;
import no.metatrack.server.auth.UserService;
import no.metatrack.server.project.Project;
import no.metatrack.server.project.ProjectRole;
import no.metatrack.server.project.ProjectRoleCheck;
import no.metatrack.server.project.ProjectService;
import no.metatrack.server.sample.BulkPatchSampleRequest;
import no.metatrack.server.sample.CSVSampleSheetImportService;
import no.metatrack.server.sample.LinkSamplesRequest;
import no.metatrack.server.sample.Sample;
import no.metatrack.server.sample.SampleService;
import no.metatrack.server.stats.StatisticsService;
import no.metatrack.server.stats.StorageStatistics;
import no.metatrack.server.sample.metadata.CreateSampleMetadataFieldRequest;
import no.metatrack.server.sample.metadata.SampleMetadataFieldService;
import no.metatrack.server.sample.metadata.SampleMetadataFieldType;
import no.metatrack.server.sample.metadata.SampleMetadataService;
import no.metatrack.server.sample.vocabulary.PutSampleVocabularyRequest;
import no.metatrack.server.sample.vocabulary.SampleVocabularyManagementService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.time.Instant;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@QuarkusTest
@QuarkusTestResource(value = SubProjectDatabase.class, restrictToAnnotatedClass = true)
@TestProfile(SubProjectTestProfile.class)
@TestTransaction
class SubProjectScopeTest {
    private static final UUID OWNER = UUID.randomUUID();
    private static final UUID EDITOR = UUID.randomUUID();
    private static final UUID VIEWER = UUID.randomUUID();
    private static final UUID PARENT_ADMIN = UUID.randomUUID();

    @Inject ProjectService projectService;
    @Inject ProjectRoleCheck roleCheck;
    @Inject SampleService sampleService;
    @Inject AssayService assayService;
    @Inject FileService fileService;
    @Inject StatisticsService statisticsService;
    @Inject FileIngestService fileIngestService;
    @Inject PresignUrlService presignService;
    @Inject CSVSampleSheetImportService sampleImport;
    @Inject CSVExperimentImportService experimentImport;
    @Inject SampleMetadataFieldService fieldService;
    @Inject SampleMetadataService metadataService;
    @Inject SampleVocabularyManagementService vocabularyService;
    @Inject EntityManager entityManager;
    @Inject ObjectMapper mapper;
    @Inject Validator validator;
    @TempDir Path directory;

    UserService users;
    ObjectStorage storage;
    Fixture committedFixture;
    UUID committedVocabulary;

    @Inject no.metatrack.server.project.ProjectPublicationService publicationService;

    @Test
    void publicationsRoundTripAndCascadeWithProjectDeletion() {
        Project project = projectService.createProject(new no.metatrack.server.project.CreateProjectRequest(
                "publications", null, "Organization", null, "Detailed", "Notes"), OWNER.toString());
        Long projectId = project.id;
        var created = publicationService.create(projectId, new no.metatrack.server.project.PublicationRequest(
                "Title", List.of("https://example.org/one", "https://example.org/two"),
                List.of("urn:example:one", "urn:example:two"), "10.1234/example"));
        entityManager.flush();
        entityManager.clear();
        var stored = publicationService.get(projectId, created.id());
        assertEquals(created, stored);
        assertThrows(NotFoundException.class, () -> publicationService.get(-1L, created.id()));
        publicationService.replace(projectId, created.id(), new no.metatrack.server.project.PublicationRequest(
                "Updated", null, null, null));
        entityManager.flush();
        entityManager.clear();
        var updated = publicationService.get(projectId, created.id());
        assertEquals("Updated", updated.title());
        assertTrue(updated.links().isEmpty());
        assertTrue(updated.pids().isEmpty());
        assertNull(updated.doi());
        publicationService.delete(projectId, created.id());
        entityManager.flush();
        assertTrue(publicationService.list(projectId).isEmpty());
        var remaining = publicationService.create(projectId, new no.metatrack.server.project.PublicationRequest(
                "Remaining", List.of("https://example.org"), List.of("urn:example:remaining"), null));
        entityManager.flush();
        entityManager.clear();
        projectService.deleteProject(projectId);
        entityManager.flush();
        entityManager.clear();
        assertThrows(NotFoundException.class, () -> publicationService.get(projectId, remaining.id()));
        assertEquals(0L, ((Number) entityManager.createNativeQuery(
                "select count(*) from project_publication_link where publication_id = :id")
                .setParameter("id", remaining.id()).getSingleResult()).longValue());
        assertEquals(0L, ((Number) entityManager.createNativeQuery(
                "select count(*) from project_publication_pid where publication_id = :id")
                .setParameter("id", remaining.id()).getSingleResult()).longValue());
    }

    @Test
    void subProjectsInheritOrganizationAndCanOverrideIt() {
        Fixture f = fixture();
        assertEquals("Test organization", f.sub.dataOwningOrganization);
        Project child = projectService.createSubProject(f.root.id,
                new no.metatrack.server.project.CreateSubProjectRequest(
                        "override", null, List.of(), "Another organization", null, "Details", "Notes"), OWNER.toString());
        assertEquals("Another organization", child.dataOwningOrganization);
        assertEquals("Details", child.detailedDescription);
        assertEquals("Notes", child.comments);
        assertEquals("Test organization", f.root.dataOwningOrganization);
    }

    @Test
    void subProjectsInheritTheRorIdOnlyTogetherWithTheOrganization() {
        Fixture f = fixture();
        String rorId = "https://ror.org/00wge5k78";
        projectService.updateProject(f.root.id, new no.metatrack.server.project.UpdateProjectRequest(
                null, null, null, rorId, null, null));

        Project inherited = projectService.createSubProject(f.root.id, "inherited", null, List.of(), OWNER.toString());
        assertEquals("Test organization", inherited.dataOwningOrganization);
        assertEquals(rorId, inherited.dataOwningOrganizationRorId);

        Project overridden = projectService.createSubProject(f.root.id,
                new no.metatrack.server.project.CreateSubProjectRequest(
                        "overridden", null, List.of(), "Another organization", null, null, null), OWNER.toString());
        assertNull(overridden.dataOwningOrganizationRorId);
    }

    @AfterEach
    void cleanCommittedFixture() {
        if (committedFixture == null) return;
        Fixture f = committedFixture;
        QuarkusTransaction.requiringNew().run(() -> {
            if (committedVocabulary != null) {
                GlobalAssayVocabulary.deleteById(committedVocabulary);
            }
            List<Long> roots = List.of(f.root.id, f.foreign.project.id);
            entityManager.createNativeQuery("delete from file where assay_id in (select id from assay where project_id in (:roots))")
                    .setParameter("roots", roots).executeUpdate();
            entityManager.createNativeQuery("delete from assay_sample where assay_id in (select id from assay where project_id in (:roots))")
                    .setParameter("roots", roots).executeUpdate();
            entityManager.createNativeQuery("delete from assay where project_id in (:roots)")
                    .setParameter("roots", roots).executeUpdate();
            entityManager.createNativeQuery("delete from sample where project_id in (:roots)")
                    .setParameter("roots", roots).executeUpdate();
            List<Long> projects = List.of(f.root.id, f.foreign.project.id, f.sub.id, f.sibling.id);
            entityManager.createNativeQuery("delete from project_member where project_id in (:projects)")
                    .setParameter("projects", projects).executeUpdate();
            entityManager.createNativeQuery("delete from project where parent_project_id in (:roots)")
                    .setParameter("roots", roots).executeUpdate();
            entityManager.createNativeQuery("delete from project where id in (:roots)")
                    .setParameter("roots", roots).executeUpdate();
            assertEquals(0L, Project.count("id in ?1", projects));
        });
    }

    private Fixture committedFixture(boolean metadata) {
        // Import rows suspend the test transaction and must see committed fixtures.
        committedFixture = QuarkusTransaction.requiringNew().call(() -> {
            Fixture f = fixture();
            if (metadata) configureMetadata(f.root);
            return f;
        });
        return committedFixture;
    }

    private void addCommittedVisibleSample(Fixture fixture, String name) {
        QuarkusTransaction.requiringNew().run(() -> {
            Project root = Project.<Project>findByIdOptional(fixture.root.id).orElseThrow();
            Project subProject = Project.<Project>findByIdOptional(fixture.sub.id).orElseThrow();
            Sample sample = sample(root, name);
            subProject.linkedSamples.add(sample);
            entityManager.flush();
        });
    }

    @BeforeEach
    void mockExternalServices() {
        users = mock(UserService.class);
        storage = mock(S3ObjectStorage.class);
        QuarkusMock.installMockForType(users, UserService.class);
        QuarkusMock.installMockForType(storage, ObjectStorage.class);
        asUser(OWNER);
    }

    @Test
    void viewerSeesOnlyLinkedSamplesAndTheirAssayFiles() {
        Fixture f = fixture();
        asUser(VIEWER);
        assertTrue(roleCheck.isAtLeast(f.sub.id, ProjectRole.VIEWER));
        assertFalse(roleCheck.isAtLeast(f.sub.id, ProjectRole.EDITOR));
        assertEquals(List.of(f.visible), sampleService.getAllSamples(f.sub.id));
        assertEquals(List.of(f.shared), assayService.getAllAssaysInProject(f.sub.id));
        assertEquals(List.of(f.visible), assayService.getAllSamplesInAssay(f.sub.id, f.shared.id));
        assertEquals(List.of(f.visibleFile), fileService.getAllFilesInAssay(f.sub.id, f.shared.id));
        assertEquals(List.of(f.visibleFile), fileService.getAllFilesInSample(f.sub.id, f.visible.id));
        assertEquals(List.of(f.visibleFile), fileService.getFilesInSampleAndAssay(f.sub.id, f.shared.id, f.visible.id));
        assertEquals(List.of(f.hidden), assayService.getAllSamplesInAssay(f.sibling.id, f.shared.id));
        assertEquals(List.of(f.hiddenFile), fileService.getAllFilesInAssay(f.sibling.id, f.shared.id));
    }

    @Test
    void sampleAssaysRespectLinkedSampleScope() {
        Fixture f = fixture();
        asUser(VIEWER);
        assertEquals(List.of(f.shared), assayService.getAllAssaysInSample(f.sub.id, f.visible.id));
        assertThrows(NotFoundException.class, () -> assayService.getAllAssaysInSample(f.sub.id, f.hidden.id));
        assertThrows(NotFoundException.class, () -> assayService.getAllAssaysInSample(f.sub.id, f.foreign.id));
        asUser(OWNER);
        assertEquals(Set.of(f.shared, f.hiddenAssay),
                Set.copyOf(assayService.getAllAssaysInSample(f.root.id, f.hidden.id)));
    }

    @Test
    void storageStatisticsCountOnlyUploadedFilesOfLinkedSamples() {
        Fixture f = fixture();
        f.visibleFile.status = UploadStatus.UPLOADED;
        f.hiddenFile.status = UploadStatus.UPLOADED;
        f.visibleFile.objectKey = f.root.id + "/visible";
        f.hiddenFile.objectKey = f.root.id + "/hidden";
        entityManager.flush();
        when(storage.listObjects(f.root.id + "/")).thenReturn(List.of(
                new StorageObjectMetadata(f.visibleFile.objectKey, 10L),
                new StorageObjectMetadata(f.hiddenFile.objectKey, 20L),
                new StorageObjectMetadata(f.root.id + "/untracked", 100L)));
        assertEquals(new StorageStatistics(1L, 10L), statisticsService.getProjectStorageStatistics(f.sub.id));
        assertEquals(new StorageStatistics(1L, 20L), statisticsService.getProjectStorageStatistics(f.sibling.id));
        assertEquals(new StorageStatistics(2L, 30L), statisticsService.getProjectStorageStatistics(f.root.id));
        verify(storage, never()).listObjects(f.sub.id + "/");
    }

    @Test
    void rootRetainsAllSamplesAssaysAndFiles() {
        Fixture f = fixture();
        assertEquals(Set.of(f.visible, f.hidden), Set.copyOf(sampleService.getAllSamples(f.root.id)));
        assertEquals(Set.of(f.shared, f.hiddenAssay), Set.copyOf(assayService.getAllAssaysInProject(f.root.id)));
        assertEquals(Set.of(f.visible, f.hidden), Set.copyOf(assayService.getAllSamplesInAssay(f.root.id, f.shared.id)));
        assertEquals(Set.of(f.visibleFile, f.hiddenFile), Set.copyOf(fileService.getAllFilesInAssay(f.root.id, f.shared.id)));
    }

    @Test
    void knownHiddenAndForeignSampleIdsAndNamesRemainInaccessible() {
        Fixture f = fixture();
        assertThrows(NotFoundException.class, () -> sampleService.getSampleById(f.hidden.id, f.sub.id));
        assertThrows(NotFoundException.class, () -> sampleService.getSampleByName(f.hidden.name, f.sub.id));
        assertThrows(NotFoundException.class, () -> sampleService.getSampleById(f.foreign.id, f.sub.id));
        assertThrows(NotFoundException.class, () -> fileService.getAllFilesInSample(f.sub.id, f.hidden.id));
        assertThrows(NotFoundException.class,
                () -> fileService.getFilesInSampleAndAssay(f.sub.id, f.shared.id, f.hidden.id));
    }

    @Test
    void knownHiddenAndForeignAssayIdsRemainInaccessible() {
        Fixture f = fixture();
        assertThrows(NotFoundException.class, () -> assayService.getAssayById(f.sub.id, f.hiddenAssay.id));
        assertThrows(NotFoundException.class, () -> assayService.getAssayById(f.root.id, f.foreignAssay.id));
        assertThrows(NotFoundException.class, () -> fileService.getAllFilesInAssay(f.sub.id, f.hiddenAssay.id));
        assertThrows(NotFoundException.class, () -> assayService.getAllSamplesInAssay(f.sub.id, f.foreignAssay.id));
    }

    @Test
    void foreignAssayCannotBePatchedDeletedOrAssignedSamples() {
        Fixture f = fixture();
        assertThrows(NotFoundException.class, () -> assayService.updateAssay(f.root.id, f.foreignAssay.id,
                "changed", null, null, null, null, null, null, null, null));
        assertThrows(NotFoundException.class, () -> assayService.deleteAssay(f.root.id, f.foreignAssay.id));
        assertThrows(NotFoundException.class,
                () -> assayService.addSamplesToAssay(f.sub.id, List.of(f.visible.name), f.foreignAssay.id));
        assertThrows(NotFoundException.class,
                () -> assayService.removeSamplesFromAssay(f.sub.id, List.of(f.visible.name), f.foreignAssay.id));
        assertEquals("foreign-assay", f.foreignAssay.name);
        assertEquals(Set.of(f.foreign), f.foreignAssay.samples);
    }

    @Test
    void editorCannotExpandOrShrinkCuratedScope() {
        Fixture f = fixture();
        asUser(EDITOR);
        assertTrue(roleCheck.isAtLeast(f.sub.id, ProjectRole.EDITOR));
        assertStatus(403, () -> sampleService.linkSamples(f.sub.id, List.of(f.hidden.id)));
        assertStatus(403, () -> sampleService.unlinkSamples(f.sub.id, List.of(f.visible.id)));
        assertEquals(Set.of(f.visible), f.sub.linkedSamples);
    }

    @Test
    void parentAdminCanLinkAndUnlinkWithoutSubProjectMembership() {
        Fixture f = fixture();
        asUser(PARENT_ADMIN);
        sampleService.linkSamples(f.sub.id, List.of(f.hidden.id));
        entityManager.flush();
        assertEquals(Set.of(f.visible, f.hidden), Set.copyOf(sampleService.getAllSamples(f.sub.id)));
        sampleService.unlinkSamples(f.sub.id, List.of(f.hidden.id));
        entityManager.flush();
        assertEquals(List.of(f.visible), sampleService.getAllSamples(f.sub.id));
        assertTrue(Sample.findByIdOptional(f.hidden.id).isPresent());
    }

    @Test
    void linkRejectsForeignRootSamples() {
        Fixture f = fixture();
        asUser(PARENT_ADMIN);
        assertStatus(400, () -> sampleService.linkSamples(f.sub.id, List.of(f.foreign.id)));
        assertEquals(Set.of(f.visible), f.sub.linkedSamples);
    }

    @Test
    void linkRequestRequiresIdsButAcceptsAnEmptyNoOp() {
        assertFalse(validator.validate(new LinkSamplesRequest(null)).isEmpty());
        assertFalse(validator.validate(new LinkSamplesRequest(Arrays.asList((UUID) null))).isEmpty());
        assertTrue(validator.validate(new LinkSamplesRequest(List.of())).isEmpty());
        Fixture f = fixture();
        sampleService.linkSamples(f.sub.id, List.of());
        sampleService.unlinkSamples(f.sub.id, List.of());
        assertEquals(Set.of(f.visible), f.sub.linkedSamples);
    }

    @Test
    void subProjectCannotPhysicallyDeleteSharedSamplesOrAssays() {
        Fixture f = fixture();
        asUser(EDITOR);
        assertThrows(ForbiddenException.class, () -> sampleService.deleteSample(f.sub.id, f.visible.id));
        assertThrows(ForbiddenException.class, () -> assayService.deleteAssay(f.sub.id, f.shared.id));
        assertTrue(Sample.findByIdOptional(f.visible.id).isPresent());
        assertTrue(Assay.findByIdOptional(f.shared.id).isPresent());
        assertEquals(Set.of(f.visible, f.hidden), f.shared.samples);
    }

    @Test
    void rootCanStillDeleteSamplesAndAssays() {
        Fixture f = fixture();
        Sample disposable = sample(f.root, "disposable");
        Assay empty = assayService.createAssay(f.root.id, "empty", null, null, null, null, null, null, null, null);
        entityManager.flush();
        entityManager.clear();
        sampleService.deleteSample(f.root.id, disposable.id);
        assayService.deleteAssay(f.root.id, empty.id);
        entityManager.flush();
        assertTrue(Sample.findByIdOptional(disposable.id).isEmpty());
        assertTrue(Assay.findByIdOptional(empty.id).isEmpty());
    }

    @Test
    void subProjectCannotCreateAnInvisibleEmptyAssay() {
        Fixture f = fixture();
        assertThrows(ForbiddenException.class,
                () -> assayService.createAssay(f.sub.id, "empty", null, null, null, null, null, null, null, null));
    }

    @Test
    void editingVisibleAssayDoesNotChangeHiddenSampleRelationships() {
        Fixture f = fixture();
        assayService.updateAssay(f.sub.id, f.shared.id, "updated", null, null, null, null, null, null, null, null);
        assertEquals("updated", f.shared.name);
        assertFalse(assayService.removeSamplesFromAssay(f.sub.id, List.of(f.hidden.name), f.shared.id).isEmpty());
        assertTrue(f.shared.samples.contains(f.hidden));
        assertTrue(assayService.removeSamplesFromAssay(f.sub.id, List.of(f.visible.name), f.shared.id).isEmpty());
        assertEquals(Set.of(f.hidden), f.shared.samples);
        entityManager.flush();
        entityManager.clear();
        assertTrue(File.findByUuidOptional(f.hiddenFile.uuid).isPresent());
        assertTrue(File.findByUuidOptional(f.visibleFile.uuid).isEmpty());
    }

    @Test
    void fileDeleteChecksSampleScopeBeforeTouchingStorage() {
        Fixture f = fixture();
        assertThrows(NotFoundException.class,
                () -> fileIngestService.deleteFile(f.sub.id, f.hiddenFile.uuid));
        assertThrows(NotFoundException.class,
                () -> fileIngestService.deleteFile(f.sub.id, f.visibleFile.uuid));
        assertThrows(NotFoundException.class,
                () -> fileIngestService.deleteFile(f.foreign.project.id, f.visibleFile.uuid));
        assertThrows(NotFoundException.class,
                () -> fileIngestService.deleteFile(f.root.id, UUID.randomUUID()));
        verifyNoInteractions(storage);
    }

    @Test
    void visibleFileCanBeDeletedWithoutDeletingHiddenFiles() {
        Fixture f = fixture();
        f.visibleFile.status = UploadStatus.UPLOADED;
        assertTrue(f.visible.files.contains(f.visibleFile));
        fileIngestService.deleteFile(f.root.id, f.visibleFile.uuid);
        verify(storage).purgeAllVersions(f.visibleFile.objectKey);
        verifyNoMoreInteractions(storage);
        assertFalse(f.visible.files.contains(f.visibleFile));
        entityManager.flush();
        entityManager.clear();
        assertTrue(File.findByUuidOptional(f.visibleFile.uuid).isEmpty());
        assertTrue(File.findByUuidOptional(f.hiddenFile.uuid).isPresent());
        Sample sample = Sample.findById(f.visible.id);
        assertTrue(sample.files.isEmpty());
        Assay assay = Assay.findById(f.shared.id);
        assertEquals(Set.of(f.visible.id, f.hidden.id), assay.samples.stream().map(s -> s.id).collect(java.util.stream.Collectors.toSet()));
        assertThrows(NotFoundException.class, () -> fileIngestService.deleteFile(f.root.id, f.visibleFile.uuid));
    }

    @Test
    void pendingFileCannotBeDeleted() {
        Fixture f = fixture();
        assertStatus(409, () -> fileIngestService.deleteFile(f.root.id, f.visibleFile.uuid));
        verifyNoInteractions(storage);
        assertTrue(File.findByUuidOptional(f.visibleFile.uuid).isPresent());
    }

    @Test
    void bothSampleAndAssayMustBelongToRequestedProject() {
        Fixture f = fixture();
        f.foreignAssay.addSample(f.visible);
        entityManager.flush();
        f.visibleFile.assay = f.foreignAssay;
        entityManager.flush();
        assertThrows(NotFoundException.class, () -> fileIngestService.deleteFile(f.root.id, f.visibleFile.uuid));
        assertThrows(NotFoundException.class, () -> fileIngestService.deleteFile(f.foreign.project.id, f.visibleFile.uuid));
        verifyNoInteractions(storage);
    }

    @Test
    void storageFailureRollsBackAndClientRetryCommitsDeletion() {
        Fixture f = committedFixture(false);
        QuarkusTransaction.requiringNew().run(() -> {
            File file = File.findByUuidOptional(f.visibleFile.uuid).orElseThrow();
            file.status = UploadStatus.UPLOADED;
        });
        doThrow(new IllegalStateException("sensitive storage details"))
                .doNothing().when(storage).purgeAllVersions(f.visibleFile.objectKey);
        QuarkusTransaction.suspendingExisting().run(() ->
                assertStatus(502, () -> fileIngestService.deleteFile(f.root.id, f.visibleFile.uuid)));
        QuarkusTransaction.requiringNew().run(() -> {
            assertTrue(File.findByUuidOptional(f.visibleFile.uuid).isPresent());
            Sample sample = Sample.findById(f.visible.id);
            assertEquals(1, sample.files.size());
        });
        QuarkusTransaction.suspendingExisting().run(() -> fileIngestService.deleteFile(f.root.id, f.visibleFile.uuid));
        QuarkusTransaction.requiringNew().run(() -> {
            assertTrue(File.findByUuidOptional(f.visibleFile.uuid).isEmpty());
            Sample sample = Sample.findById(f.visible.id);
            assertTrue(sample.files.isEmpty());
            assertTrue(Assay.findByIdOptional(f.shared.id).isPresent());
        });
        verify(storage, times(2)).purgeAllVersions(f.visibleFile.objectKey);
    }

    @Test
    void presignUsesCanonicalRootPathAndPreservesExistingKeys() {
        Fixture f = fixture();
        when(storage.presignUpload(anyString(), any())).thenReturn("upload-url");
        when(storage.presignDownload(anyString(), any())).thenReturn("download-url");
        assertEquals(f.visibleFile.objectKey, presignService.presignedUploadUrl(
                f.sub.id, f.shared.id, f.visible.name, f.visibleFile.fileName, 600).objectKey());
        assertEquals(f.visibleFile.objectKey, presignService.presignedDownloadUrl(
                f.sub.id, f.shared.id, f.visible.name, f.visibleFile.fileName, 600).objectKey());
        assertEquals(f.visibleFile.objectKey, presignService.presignedDownloadUrl(
                f.root.id, f.shared.id, f.visible.name, f.visibleFile.fileName, 600).objectKey());
        PresignedUrl newUpload = presignService.presignedUploadUrl(
                f.sub.id, f.shared.id, f.visible.name, "new.fastq", 600);
        assertTrue(newUpload.objectKey().startsWith(f.root.id + "/" + f.shared.id + "/visible/new.fastq/"));
        entityManager.flush();
        assertEquals(newUpload.objectKey(), presignService.presignedDownloadUrl(
                f.root.id, f.shared.id, f.visible.name, "new.fastq", 600).objectKey());
        verify(storage).presignUpload(f.visibleFile.objectKey, Duration.ofSeconds(600));
    }

    @Test
    void presignRejectsHiddenSamplesAndForeignAssaysBeforeStorageAccess() {
        Fixture f = fixture();
        assertThrows(NotFoundException.class, () -> presignService.presignedUploadUrl(
                f.sub.id, f.shared.id, f.hidden.name, "reads.fastq", 600));
        assertThrows(NotFoundException.class, () -> presignService.presignedDownloadUrl(
                f.sub.id, f.shared.id, f.hidden.name, "reads.fastq", 600));
        assertThrows(NotFoundException.class, () -> presignService.presignedUploadUrl(
                f.sub.id, f.foreignAssay.id, f.visible.name, "reads.fastq", 600));
        verifyNoInteractions(storage);
    }

    @Test
    void presignRejectsFilePathWithMismatchedSampleRelationship() {
        Fixture f = fixture();
        f.visibleFile.sample = f.hidden;
        entityManager.flush();
        assertThrows(NotFoundException.class, () -> presignService.presignedDownloadUrl(
                f.sub.id, f.shared.id, f.visible.name, "reads.fastq", 600));
        assertThrows(NotFoundException.class, () -> presignService.presignedUploadUrl(
                f.sub.id, f.shared.id, f.visible.name, "reads.fastq", 600));
        verifyNoInteractions(storage);
    }

    @Test
    void sampleCsvUsesRootMetadataAndOwnershipAndLinksOnlyNewSamples() throws Exception {
        Fixture f = committedFixture(true);
        Path csv = Files.writeString(directory.resolve("samples.csv"), "name,custom_status\nnew-sample,known\nhidden,known\ninvalid,unknown\n");
        var result = sampleImport.importNewSamples(f.sub.id, csv.toFile());
        entityManager.flush();
        assertEquals(1, result.acceptedCount());
        assertEquals(2, result.errors().size());
        Sample created = sampleService.getSampleByName("new-sample", f.sub.id);
        assertEquals(f.root.id, created.project.id);
        assertEquals(Map.of("custom_status", "known"), metadataService.getActiveMetadata(List.of(created)).get(created.id));
        assertTrue(Sample.findBySampleNameInProject("invalid", f.root.id).isEmpty());
        assertTrue(Sample.findBySampleNameInProject("hidden", f.sub.id).isEmpty());
        assertTrue(Sample.findBySampleNameInProject("new-sample", f.sibling.id).isEmpty());
        assertEquals(created.id, sampleService.getSampleByName("new-sample", f.root.id).id);
    }

    @Test
    void bulkPatchUsesRootRulesAndCannotChangeHiddenSamples() throws Exception {
        Fixture f = fixture();
        configureMetadata(f.root);
        asUser(EDITOR);
        assertTrue(roleCheck.isAtLeast(f.sub.id, ProjectRole.EDITOR));
        BulkPatchSampleRequest request = mapper.readValue("""
                {"sampleData":[
                  {"name":"visible","alias":"edited","customMetadata":{"custom_status":"known"}},
                  {"name":"hidden","alias":"forbidden"}
                ]}
                """, BulkPatchSampleRequest.class);
        var errors = sampleService.bulkPatchSamples(f.sub.id, request);
        entityManager.flush();
        assertEquals(1, errors.size());
        assertEquals("edited", f.visible.alias);
        assertNull(f.hidden.alias);
        assertEquals(Map.of("custom_status", "known"), metadataService.getActiveMetadata(List.of(f.visible)).get(f.visible.id));
        BulkPatchSampleRequest invalid = mapper.readValue("""
                {"sampleData":[{"name":"visible","alias":"invalid","customMetadata":{"custom_status":"unknown"}}]}
                """, BulkPatchSampleRequest.class);
        assertEquals(1, sampleService.bulkPatchSamples(f.sub.id, invalid).size());
        assertEquals("edited", f.visible.alias);
    }

    @Test
    void inheritedMetadataAndVocabulariesAreReadableButNotConfigurableInSubProject() {
        Fixture f = fixture();
        configureMetadata(f.root);
        assertEquals("custom_status", fieldService.list(f.sub.id, false).getFirst().key);
        assertEquals(vocabularyService.list(f.root.id), vocabularyService.list(f.sub.id));
        assertEquals(vocabularyService.get(f.root.id, "custom_status"), vocabularyService.get(f.sub.id, "custom_status"));
        assertThrows(ForbiddenException.class, () -> fieldService.create(f.sub.id,
                new CreateSampleMetadataFieldRequest("new_field", "New", SampleMetadataFieldType.TEXT, null)));
        assertThrows(ForbiddenException.class, () -> vocabularyService.replace(f.sub.id, "custom_status",
                new PutSampleVocabularyRequest(List.of("changed"))));
    }

    @Test
    void experimentCsvImportsOnlyVisibleSamplesUsingRootFilePaths() throws Exception {
        Fixture f = committedFixture(false);
        addCommittedVisibleSample(f, "new-visible");
        Path csv = Files.writeString(directory.resolve("experiments.csv"),
                "Sample,File Name,File md5,Forward File Name,Forward File md5,Reverse File Name,Reverse File md5\n"
                        + "new-visible,,,,,,\n"
                        + "visible,import.fastq,abc,forward.fastq,def,reverse.fastq,ghi\n"
                        + "hidden,secret.fastq,abc,secret-forward.fastq,def,secret-reverse.fastq,ghi\n"
                        + "visible,import.fastq,abc,duplicate-row.fastq,def,,\n"
                        + "visible,rollback.fastq,abc,reads.fastq,conflicting,,\n");
        var result = experimentImport.importIntoAssay(f.sub.id, f.shared.id, csv.toFile());
        entityManager.flush();
        assertEquals(1, result.acceptedCount());
        assertEquals(3, result.errors().size());
        File imported = File.findByVirtualPathOptional(
                PresignUrlService.virtualPath(f.root.id, f.shared.id, "visible", "import.fastq")).orElseThrow();
        assertEquals(f.visible.id, imported.sample.id);
        assertEquals(f.shared.id, imported.assay.id);
        assertEquals("abc", imported.md5);
        assertEquals(ReadRole.SINGLE, imported.readRole);
        assertEquals(ReadRole.FORWARD, File.findByVirtualPathOptional(
                PresignUrlService.virtualPath(f.root.id, f.shared.id, "visible", "forward.fastq")).orElseThrow().readRole);
        assertEquals(ReadRole.REVERSE, File.findByVirtualPathOptional(
                PresignUrlService.virtualPath(f.root.id, f.shared.id, "visible", "reverse.fastq")).orElseThrow().readRole);
        assertTrue(assayService.getAllSamplesInAssay(f.sub.id, f.shared.id).stream()
                .anyMatch(associated -> associated.name.equals("new-visible")));
        for (String rejected : List.of("duplicate-row.fastq", "rollback.fastq")) {
            assertTrue(File.findByVirtualPathOptional(
                    PresignUrlService.virtualPath(f.root.id, f.shared.id, "visible", rejected)).isEmpty());
        }
        assertEquals(List.of(f.hiddenFile.uuid), fileService.getAllFilesInAssay(f.sibling.id, f.shared.id)
                .stream().map(file -> file.uuid).toList());
        assertTrue(File.findByVirtualPathOptional(
                PresignUrlService.virtualPath(f.root.id, f.shared.id, "hidden", "secret.fastq")).isEmpty());
    }

    @Test
    void experimentCsvVocabularyFailureDoesNotMutateRowAndLaterValidRowCommits() throws Exception {
        Fixture f = committedFixture(false);
        addCommittedVisibleSample(f, "new-visible");
        committedVocabulary = QuarkusTransaction.requiringNew().call(() -> {
            GlobalAssayVocabulary vocabulary = new GlobalAssayVocabulary();
            vocabulary.fieldKey = "sequencing_platform";
            vocabulary.createdOn = Instant.now();
            vocabulary.modifiedOn = vocabulary.createdOn;
            GlobalAssayVocabularyTerm term = new GlobalAssayVocabularyTerm();
            term.vocabulary = vocabulary;
            term.value = "known";
            vocabulary.terms.add(term);
            vocabulary.persist();
            return vocabulary.id;
        });
        Path csv = Files.writeString(directory.resolve("vocabulary-experiments.csv"),
                "Sample,Sequencing platform,Insert Size,File Name,File md5\n"
                        + "new-visible,unknown,999,rejected.fastq,abc\n"
                        + "new-visible,known,100,accepted.fastq,def\n");
        var result = experimentImport.importIntoAssay(f.sub.id, f.shared.id, csv.toFile());
        assertEquals(1, result.acceptedCount());
        assertEquals(1, result.errors().size());
        assertEquals("Row 1", result.errors().getFirst().row());
        assertEquals("Sequencing platform", result.errors().getFirst().field());
        Assay updated = assayService.getAssayById(f.sub.id, f.shared.id);
        assertEquals("known", updated.sequencingPlatform);
        assertEquals(100, updated.insertSize);
        assertTrue(File.findByVirtualPathOptional(
                PresignUrlService.virtualPath(f.root.id, f.shared.id, "new-visible", "rejected.fastq")).isEmpty());
        File accepted = File.findByVirtualPathOptional(
                PresignUrlService.virtualPath(f.root.id, f.shared.id, "new-visible", "accepted.fastq")).orElseThrow();
        assertEquals(ReadRole.SINGLE, accepted.readRole);
        assertEquals(f.root.id, accepted.sample.project.id);
        assertTrue(updated.samples.stream().anyMatch(associated -> associated.name.equals("new-visible")));
    }

    @Test
    void experimentCsvRejectsForeignAssayBeforeReadingFile() {
        Fixture f = fixture();
        assertThrows(NotFoundException.class, () -> experimentImport.importIntoAssay(f.sub.id, f.foreignAssay.id, null));
    }

    @Test
    void singleSampleCreateUsesRootOwnershipAndLinksIntoSubProject() {
        Fixture f = fixture();
        configureMetadata(f.root);
        asUser(EDITOR);
        assertTrue(roleCheck.isAtLeast(f.sub.id, ProjectRole.EDITOR));
        Sample created = createSampleWithMetadata(f.sub.id);
        entityManager.flush();
        assertEquals(f.root.id, created.project.id);
        assertEquals(created.id, sampleService.getSampleByName("single-created", f.sub.id).id);
        assertEquals(created.id, sampleService.getSampleByName("single-created", f.root.id).id);
        assertEquals(Map.of("custom_status", "known"), metadataService.getActiveMetadata(List.of(created)).get(created.id));
    }

    @Test
    void editorCanPatchVisibleSampleWithRootMetadata() {
        Fixture f = fixture();
        configureMetadata(f.root);
        asUser(EDITOR);
        assertTrue(roleCheck.isAtLeast(f.sub.id, ProjectRole.EDITOR));
        assertTrue(updateSampleWithMetadata(f.sub.id, f.visible.id));
        entityManager.flush();
        assertEquals("edited", f.visible.alias);
        assertNull(f.hidden.alias);
        assertEquals(Map.of("custom_status", "known"), metadataService.getActiveMetadata(List.of(f.visible)).get(f.visible.id));
        assertFalse(updateSampleWithMetadata(f.sub.id, f.visible.id));
    }

    @Test
    void knownHiddenSampleCannotBePatched() {
        Fixture f = fixture();
        asUser(EDITOR);
        assertThrows(NotFoundException.class, () -> updateSampleWithMetadata(f.sub.id, f.hidden.id));
        assertNull(f.hidden.alias);
    }

    private Sample createSampleWithMetadata(Long projectId) {
        return sampleService.createSample(
                projectId, "single-created", null, null, null, null, null,
                null, null, null, null, null, null, null, null,
                null, null, null, null, null, null, null, null,
                null, null, null, null, null, null, null, null,
                null, null, null, null, null, null, null, null,
                null, null, null, null, null, Map.of("custom_status", "known"));
    }

    private boolean updateSampleWithMetadata(Long projectId, UUID sampleId) {
        return sampleService.updateSample(
                projectId, sampleId, null, "edited", null, null, null,
                null, null, null, null, null, null, null, null,
                null, null, null, null, null, null, null, null,
                null, null, null, null, null, null, null, null,
                null, null, null, null, null, null, null, null,
                null, null, null, null, null, null, Map.of("custom_status", "known"));
    }

    private Fixture fixture() {
        Project root = projectService.createProject(new no.metatrack.server.project.CreateProjectRequest("root", "test", "Test organization", null, null, null), OWNER.toString());
        Project other = projectService.createProject(new no.metatrack.server.project.CreateProjectRequest("other", "test", "Test organization", null, null, null), OWNER.toString());
        Sample visible = sample(root, "visible");
        Sample hidden = sample(root, "hidden");
        Sample foreign = sample(other, "foreign");
        Assay shared = assay(root, "shared", visible, hidden);
        Assay hiddenAssay = assay(root, "hidden-assay", hidden);
        Assay foreignAssay = assay(other, "foreign-assay", foreign);
        entityManager.flush();
        File visibleFile = file(shared, visible);
        File hiddenFile = file(shared, hidden);
        Project sub = projectService.createSubProject(root.id, "sub", "test", List.of(visible.id), OWNER.toString());
        Project sibling = projectService.createSubProject(root.id, "sibling", "test", List.of(hidden.id), OWNER.toString());
        projectService.addMember(sub.id, VIEWER, ProjectRole.VIEWER);
        projectService.addMember(sub.id, EDITOR, ProjectRole.EDITOR);
        projectService.addMember(root.id, PARENT_ADMIN, ProjectRole.ADMIN);
        entityManager.flush();
        return new Fixture(root, sub, sibling, visible, hidden, foreign, shared, hiddenAssay, foreignAssay, visibleFile, hiddenFile);
    }

    private Sample sample(Project root, String name) {
        Sample sample = new Sample();
        sample.project = root;
        sample.name = name;
        sample.persist();
        // Keep both sides consistent with the production create path.
        root.samples.add(sample);
        return sample;
    }

    private Assay assay(Project root, String name, Sample... samples) {
        Assay assay = new Assay();
        assay.project = root;
        assay.name = name;
        for (Sample sample : samples) assay.addSample(sample);
        assay.persist();
        root.assays.add(assay);
        return assay;
    }

    private File file(Assay assay, Sample sample) {
        File file = new File();
        file.uuid = UUID.randomUUID();
        file.sample = sample;
        file.assay = assay;
        file.fileName = "reads.fastq";
        file.virtualPath = PresignUrlService.virtualPath(assay.project.id, assay.id, sample.name, file.fileName);
        file.objectKey = "existing/" + file.uuid;
        file.status = UploadStatus.PENDING;
        file.persist();
        sample.files.add(file);
        return file;
    }

    private void configureMetadata(Project root) {
        fieldService.create(root.id,
                new CreateSampleMetadataFieldRequest("custom_status", "Status", SampleMetadataFieldType.TEXT, null));
        vocabularyService.replace(root.id, "custom_status", new PutSampleVocabularyRequest(List.of("known")));
        entityManager.flush();
    }

    private void asUser(UUID userId) {
        when(users.requireCurrentUser()).thenReturn(new CurrentUser(userId.toString(), "test", Set.of(), null, null, null));
    }

    private void assertStatus(int status, org.junit.jupiter.api.function.Executable action) {
        assertEquals(status, assertThrows(WebApplicationException.class, action).getResponse().getStatus());
    }

    private record Fixture(Project root, Project sub, Project sibling, Sample visible, Sample hidden, Sample foreign,
            Assay shared, Assay hiddenAssay, Assay foreignAssay, File visibleFile, File hiddenFile) {}
}
