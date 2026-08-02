package com.trycore.evm.project.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.trycore.evm.project.dto.ProjectCreateRequest;
import com.trycore.evm.project.dto.ProjectResponse;
import com.trycore.evm.project.dto.ProjectUpdateRequest;
import com.trycore.evm.project.entity.Project;
import com.trycore.evm.project.exception.ProjectNotFoundException;
import com.trycore.evm.project.mapper.ProjectMapper;
import com.trycore.evm.project.repository.ProjectRepository;

@ExtendWith(MockitoExtension.class)
class ProjectServiceTest {

    private static final Instant CREATED_AT = Instant.parse("2026-01-10T08:30:00Z");
    private static final LocalDate CUT_OFF = LocalDate.of(2026, 6, 30);

    @Mock
    private ProjectRepository projectRepository;

    private ProjectService projectService;

    @BeforeEach
    void setUp() {
        projectService = new ProjectService(projectRepository, new ProjectMapper());
    }

    @Test
    void createTrimsInputPersistsEntityAndReturnsResponse() {
        ProjectCreateRequest request = new ProjectCreateRequest("  Alpha  ", "  a description  ", CUT_OFF);
        Project saved = project(1L, "Alpha", "a description", CUT_OFF, CREATED_AT, CREATED_AT);
        when(projectRepository.save(any(Project.class))).thenReturn(saved);

        ProjectResponse response = projectService.create(request);

        ArgumentCaptor<Project> captor = ArgumentCaptor.forClass(Project.class);
        verify(projectRepository).save(captor.capture());
        Project toPersist = captor.getValue();
        assertThat(toPersist.getId()).isNull();
        assertThat(toPersist.getName()).isEqualTo("Alpha");
        assertThat(toPersist.getDescription()).isEqualTo("a description");
        assertThat(toPersist.getCutOffDate()).isEqualTo(CUT_OFF);

        assertThat(response.id()).isEqualTo(1L);
        assertThat(response.name()).isEqualTo("Alpha");
        assertThat(response.description()).isEqualTo("a description");
        assertThat(response.cutOffDate()).isEqualTo(CUT_OFF);
        assertThat(response.createdAt()).isEqualTo(CREATED_AT);
        assertThat(response.updatedAt()).isEqualTo(CREATED_AT);
        verifyNoMoreInteractions(projectRepository);
    }

    @Test
    void findAllReturnsMappedProjects() {
        Project first = project(1L, "Alpha", null, CUT_OFF, CREATED_AT, CREATED_AT);
        Project second = project(2L, "Beta", "beta", CUT_OFF, CREATED_AT, CREATED_AT);
        when(projectRepository.findAll()).thenReturn(List.of(first, second));

        List<ProjectResponse> result = projectService.findAll();

        assertThat(result).hasSize(2);
        assertThat(result).extracting(ProjectResponse::id).containsExactly(1L, 2L);
        assertThat(result).extracting(ProjectResponse::name).containsExactly("Alpha", "Beta");
        verify(projectRepository).findAll();
        verifyNoMoreInteractions(projectRepository);
    }

    @Test
    void findAllReturnsEmptyListWhenNoProjects() {
        when(projectRepository.findAll()).thenReturn(List.of());

        List<ProjectResponse> result = projectService.findAll();

        assertThat(result).isEmpty();
        verify(projectRepository).findAll();
        verifyNoMoreInteractions(projectRepository);
    }

    @Test
    void findByIdReturnsProjectWhenExists() {
        Project existing = project(7L, "Gamma", "gamma", CUT_OFF, CREATED_AT, CREATED_AT);
        when(projectRepository.findById(7L)).thenReturn(Optional.of(existing));

        ProjectResponse response = projectService.findById(7L);

        assertThat(response.id()).isEqualTo(7L);
        assertThat(response.name()).isEqualTo("Gamma");
        assertThat(response.description()).isEqualTo("gamma");
        assertThat(response.createdAt()).isEqualTo(CREATED_AT);
        verify(projectRepository).findById(7L);
        verifyNoMoreInteractions(projectRepository);
    }

    @Test
    void findByIdThrowsWhenProjectDoesNotExist() {
        when(projectRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> projectService.findById(99L))
                .isInstanceOf(ProjectNotFoundException.class)
                .hasMessage("Project with id 99 was not found");

        verify(projectRepository).findById(99L);
        verifyNoMoreInteractions(projectRepository);
    }

    @Test
    void updateModifiesExistingProjectPreservingIdAndCreatedAt() {
        Project existing = project(5L, "Old name", "old", LocalDate.of(2025, 1, 1), CREATED_AT, CREATED_AT);
        when(projectRepository.findById(5L)).thenReturn(Optional.of(existing));
        when(projectRepository.saveAndFlush(any(Project.class))).thenAnswer(invocation -> invocation.getArgument(0));

        ProjectUpdateRequest request = new ProjectUpdateRequest("  New name  ", "  new desc  ", CUT_OFF);
        ProjectResponse response = projectService.update(5L, request);

        ArgumentCaptor<Project> captor = ArgumentCaptor.forClass(Project.class);
        verify(projectRepository).saveAndFlush(captor.capture());
        Project persisted = captor.getValue();
        assertThat(persisted).isSameAs(existing);
        assertThat(persisted.getId()).isEqualTo(5L);
        assertThat(persisted.getCreatedAt()).isEqualTo(CREATED_AT);
        assertThat(persisted.getName()).isEqualTo("New name");
        assertThat(persisted.getDescription()).isEqualTo("new desc");
        assertThat(persisted.getCutOffDate()).isEqualTo(CUT_OFF);

        assertThat(response.id()).isEqualTo(5L);
        assertThat(response.createdAt()).isEqualTo(CREATED_AT);
        assertThat(response.name()).isEqualTo("New name");
        verify(projectRepository).findById(5L);
        verifyNoMoreInteractions(projectRepository);
    }

    @Test
    void updateThrowsAndDoesNotSaveWhenProjectDoesNotExist() {
        when(projectRepository.findById(42L)).thenReturn(Optional.empty());

        ProjectUpdateRequest request = new ProjectUpdateRequest("Name", "desc", CUT_OFF);
        assertThatThrownBy(() -> projectService.update(42L, request))
                .isInstanceOf(ProjectNotFoundException.class)
                .hasMessage("Project with id 42 was not found");

        verify(projectRepository).findById(42L);
        verify(projectRepository, never()).saveAndFlush(any());
        verify(projectRepository, never()).save(any());
        verifyNoMoreInteractions(projectRepository);
    }

    @Test
    void deleteRemovesExistingProject() {
        Project existing = project(3L, "ToDelete", null, CUT_OFF, CREATED_AT, CREATED_AT);
        when(projectRepository.findById(3L)).thenReturn(Optional.of(existing));

        projectService.delete(3L);

        verify(projectRepository).findById(3L);
        verify(projectRepository).delete(existing);
        verifyNoMoreInteractions(projectRepository);
    }

    @Test
    void deleteThrowsAndDoesNotDeleteWhenProjectDoesNotExist() {
        when(projectRepository.findById(77L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> projectService.delete(77L))
                .isInstanceOf(ProjectNotFoundException.class)
                .hasMessage("Project with id 77 was not found");

        verify(projectRepository).findById(77L);
        verify(projectRepository, never()).delete(any());
        verifyNoMoreInteractions(projectRepository);
    }

    private static Project project(Long id, String name, String description, LocalDate cutOffDate,
            Instant createdAt, Instant updatedAt) {
        Project project = new Project();
        project.setId(id);
        project.setName(name);
        project.setDescription(description);
        project.setCutOffDate(cutOffDate);
        project.setCreatedAt(createdAt);
        project.setUpdatedAt(updatedAt);
        return project;
    }
}
