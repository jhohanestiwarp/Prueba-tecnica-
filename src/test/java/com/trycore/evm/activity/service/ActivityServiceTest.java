package com.trycore.evm.activity.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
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

import com.trycore.evm.activity.dto.ActivityCreateRequest;
import com.trycore.evm.activity.dto.ActivityResponse;
import com.trycore.evm.activity.dto.ActivityUpdateRequest;
import com.trycore.evm.activity.entity.Activity;
import com.trycore.evm.activity.exception.ActivityNotFoundException;
import com.trycore.evm.activity.mapper.ActivityMapper;
import com.trycore.evm.activity.repository.ActivityRepository;
import com.trycore.evm.project.entity.Project;
import com.trycore.evm.project.exception.ProjectNotFoundException;
import com.trycore.evm.project.repository.ProjectRepository;

@ExtendWith(MockitoExtension.class)
class ActivityServiceTest {

    private static final Long PROJECT_ID = 3L;
    private static final Long ACTIVITY_ID = 10L;
    private static final Instant CREATED_AT = Instant.parse("2026-01-10T08:30:00Z");

    @Mock
    private ActivityRepository activityRepository;

    @Mock
    private ProjectRepository projectRepository;

    private ActivityService activityService;

    @BeforeEach
    void setUp() {
        activityService = new ActivityService(activityRepository, projectRepository, new ActivityMapper());
    }

    @Test
    void createTrimsNamePersistsActivityAndReturnsResponse() {
        Project project = project(PROJECT_ID);
        when(projectRepository.findById(PROJECT_ID)).thenReturn(Optional.of(project));
        Activity saved = activity(ACTIVITY_ID, project, "Foundations",
                bd("1000.00"), bd("40.00"), bd("25.00"), bd("300.00"), CREATED_AT, CREATED_AT);
        when(activityRepository.save(any(Activity.class))).thenReturn(saved);

        ActivityCreateRequest request = new ActivityCreateRequest("  Foundations  ",
                bd("1000.00"), bd("40.00"), bd("25.00"), bd("300.00"));
        ActivityResponse response = activityService.create(PROJECT_ID, request);

        ArgumentCaptor<Activity> captor = ArgumentCaptor.forClass(Activity.class);
        verify(activityRepository).save(captor.capture());
        Activity toPersist = captor.getValue();
        assertThat(toPersist.getId()).isNull();
        assertThat(toPersist.getName()).isEqualTo("Foundations");
        assertThat(toPersist.getBac()).isEqualByComparingTo("1000.00");

        assertThat(response.id()).isEqualTo(ACTIVITY_ID);
        assertThat(response.projectId()).isEqualTo(PROJECT_ID);
        assertThat(response.name()).isEqualTo("Foundations");
        assertThat(response.bac()).isEqualByComparingTo("1000.00");
        assertThat(response.plannedProgressPercentage()).isEqualByComparingTo("40.00");
        assertThat(response.actualProgressPercentage()).isEqualByComparingTo("25.00");
        assertThat(response.actualCost()).isEqualByComparingTo("300.00");
        assertThat(response.createdAt()).isEqualTo(CREATED_AT);

        verify(projectRepository).findById(PROJECT_ID);
        verifyNoMoreInteractions(projectRepository, activityRepository);
    }

    @Test
    void createAssignsTheResolvedProjectToTheActivity() {
        Project project = project(PROJECT_ID);
        when(projectRepository.findById(PROJECT_ID)).thenReturn(Optional.of(project));
        when(activityRepository.save(any(Activity.class))).thenAnswer(invocation -> {
            Activity toSave = invocation.getArgument(0);
            toSave.setId(ACTIVITY_ID);
            return toSave;
        });

        ActivityCreateRequest request = new ActivityCreateRequest("Task",
                bd("500.00"), bd("10.00"), bd("5.00"), bd("50.00"));
        activityService.create(PROJECT_ID, request);

        ArgumentCaptor<Activity> captor = ArgumentCaptor.forClass(Activity.class);
        verify(activityRepository).save(captor.capture());
        assertThat(captor.getValue().getProject()).isSameAs(project);
    }

    @Test
    void createThrowsAndDoesNotSaveWhenProjectDoesNotExist() {
        when(projectRepository.findById(PROJECT_ID)).thenReturn(Optional.empty());

        ActivityCreateRequest request = new ActivityCreateRequest("Task",
                bd("500.00"), bd("10.00"), bd("5.00"), bd("50.00"));
        assertThatThrownBy(() -> activityService.create(PROJECT_ID, request))
                .isInstanceOf(ProjectNotFoundException.class)
                .hasMessage("Project with id 3 was not found");

        verify(projectRepository).findById(PROJECT_ID);
        verify(activityRepository, never()).save(any());
        verifyNoMoreInteractions(projectRepository);
        verifyNoInteractions(activityRepository);
    }

    @Test
    void findAllReturnsMappedActivitiesOrderedById() {
        Project project = project(PROJECT_ID);
        when(projectRepository.existsById(PROJECT_ID)).thenReturn(true);
        Activity first = activity(1L, project, "A", bd("100.00"), bd("10.00"), bd("5.00"), bd("10.00"),
                CREATED_AT, CREATED_AT);
        Activity second = activity(2L, project, "B", bd("200.00"), bd("20.00"), bd("15.00"), bd("20.00"),
                CREATED_AT, CREATED_AT);
        when(activityRepository.findAllByProjectIdOrderByIdAsc(PROJECT_ID)).thenReturn(List.of(first, second));

        List<ActivityResponse> result = activityService.findAll(PROJECT_ID);

        assertThat(result).hasSize(2);
        assertThat(result).extracting(ActivityResponse::id).containsExactly(1L, 2L);
        assertThat(result).extracting(ActivityResponse::projectId).containsOnly(PROJECT_ID);
        verify(projectRepository).existsById(PROJECT_ID);
        verify(activityRepository).findAllByProjectIdOrderByIdAsc(PROJECT_ID);
        verifyNoMoreInteractions(projectRepository, activityRepository);
    }

    @Test
    void findAllReturnsEmptyListWhenProjectHasNoActivities() {
        when(projectRepository.existsById(PROJECT_ID)).thenReturn(true);
        when(activityRepository.findAllByProjectIdOrderByIdAsc(PROJECT_ID)).thenReturn(List.of());

        List<ActivityResponse> result = activityService.findAll(PROJECT_ID);

        assertThat(result).isEmpty();
        verify(projectRepository).existsById(PROJECT_ID);
        verify(activityRepository).findAllByProjectIdOrderByIdAsc(PROJECT_ID);
        verifyNoMoreInteractions(projectRepository, activityRepository);
    }

    @Test
    void findAllThrowsWhenProjectDoesNotExist() {
        when(projectRepository.existsById(PROJECT_ID)).thenReturn(false);

        assertThatThrownBy(() -> activityService.findAll(PROJECT_ID))
                .isInstanceOf(ProjectNotFoundException.class)
                .hasMessage("Project with id 3 was not found");

        verify(projectRepository).existsById(PROJECT_ID);
        verifyNoMoreInteractions(projectRepository);
        verifyNoInteractions(activityRepository);
    }

    @Test
    void findByIdReturnsActivityWhenItBelongsToProject() {
        Project project = project(PROJECT_ID);
        Activity existing = activity(ACTIVITY_ID, project, "Task", bd("800.00"), bd("30.00"), bd("20.00"),
                bd("150.00"), CREATED_AT, CREATED_AT);
        when(activityRepository.findByIdAndProjectId(ACTIVITY_ID, PROJECT_ID)).thenReturn(Optional.of(existing));

        ActivityResponse response = activityService.findById(PROJECT_ID, ACTIVITY_ID);

        assertThat(response.id()).isEqualTo(ACTIVITY_ID);
        assertThat(response.projectId()).isEqualTo(PROJECT_ID);
        assertThat(response.name()).isEqualTo("Task");
        verify(activityRepository).findByIdAndProjectId(ACTIVITY_ID, PROJECT_ID);
        verifyNoMoreInteractions(activityRepository);
        verifyNoInteractions(projectRepository);
    }

    @Test
    void findByIdThrowsWhenActivityDoesNotExist() {
        when(activityRepository.findByIdAndProjectId(ACTIVITY_ID, PROJECT_ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> activityService.findById(PROJECT_ID, ACTIVITY_ID))
                .isInstanceOf(ActivityNotFoundException.class)
                .hasMessage("Activity with id 10 was not found in project 3");

        verify(activityRepository).findByIdAndProjectId(ACTIVITY_ID, PROJECT_ID);
        verifyNoMoreInteractions(activityRepository);
        verifyNoInteractions(projectRepository);
    }

    @Test
    void findByIdThrowsWhenActivityBelongsToAnotherProject() {
        when(activityRepository.findByIdAndProjectId(ACTIVITY_ID, 999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> activityService.findById(999L, ACTIVITY_ID))
                .isInstanceOf(ActivityNotFoundException.class)
                .hasMessage("Activity with id 10 was not found in project 999");

        verify(activityRepository).findByIdAndProjectId(ACTIVITY_ID, 999L);
        verifyNoMoreInteractions(activityRepository);
        verifyNoInteractions(projectRepository);
    }

    @Test
    void updateModifiesActivityPreservingIdProjectAndCreatedAt() {
        Project project = project(PROJECT_ID);
        Activity existing = activity(ACTIVITY_ID, project, "Old", bd("100.00"), bd("10.00"), bd("5.00"),
                bd("10.00"), CREATED_AT, CREATED_AT);
        when(activityRepository.findByIdAndProjectId(ACTIVITY_ID, PROJECT_ID)).thenReturn(Optional.of(existing));
        when(activityRepository.saveAndFlush(any(Activity.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        ActivityUpdateRequest request = new ActivityUpdateRequest("  New name  ",
                bd("2000.00"), bd("60.00"), bd("45.00"), bd("900.00"));
        ActivityResponse response = activityService.update(PROJECT_ID, ACTIVITY_ID, request);

        ArgumentCaptor<Activity> captor = ArgumentCaptor.forClass(Activity.class);
        verify(activityRepository).saveAndFlush(captor.capture());
        Activity persisted = captor.getValue();
        assertThat(persisted).isSameAs(existing);
        assertThat(persisted.getId()).isEqualTo(ACTIVITY_ID);
        assertThat(persisted.getProject()).isSameAs(project);
        assertThat(persisted.getCreatedAt()).isEqualTo(CREATED_AT);
        assertThat(persisted.getName()).isEqualTo("New name");
        assertThat(persisted.getBac()).isEqualByComparingTo("2000.00");

        assertThat(response.id()).isEqualTo(ACTIVITY_ID);
        assertThat(response.projectId()).isEqualTo(PROJECT_ID);
        assertThat(response.createdAt()).isEqualTo(CREATED_AT);
        assertThat(response.name()).isEqualTo("New name");
        assertThat(response.actualCost()).isEqualByComparingTo("900.00");
        verify(activityRepository).findByIdAndProjectId(ACTIVITY_ID, PROJECT_ID);
        verifyNoMoreInteractions(activityRepository);
        verifyNoInteractions(projectRepository);
    }

    @Test
    void updateUsesSaveAndFlushToRefreshUpdatedAt() {
        Project project = project(PROJECT_ID);
        Activity existing = activity(ACTIVITY_ID, project, "Old", bd("100.00"), bd("10.00"), bd("5.00"),
                bd("10.00"), CREATED_AT, CREATED_AT);
        when(activityRepository.findByIdAndProjectId(ACTIVITY_ID, PROJECT_ID)).thenReturn(Optional.of(existing));
        when(activityRepository.saveAndFlush(any(Activity.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        ActivityUpdateRequest request = new ActivityUpdateRequest("Name",
                bd("100.00"), bd("10.00"), bd("5.00"), bd("10.00"));
        activityService.update(PROJECT_ID, ACTIVITY_ID, request);

        verify(activityRepository).saveAndFlush(existing);
        verify(activityRepository, never()).save(any());
    }

    @Test
    void updateThrowsAndDoesNotSaveWhenActivityDoesNotExist() {
        when(activityRepository.findByIdAndProjectId(ACTIVITY_ID, PROJECT_ID)).thenReturn(Optional.empty());

        ActivityUpdateRequest request = new ActivityUpdateRequest("Name",
                bd("100.00"), bd("10.00"), bd("5.00"), bd("10.00"));
        assertThatThrownBy(() -> activityService.update(PROJECT_ID, ACTIVITY_ID, request))
                .isInstanceOf(ActivityNotFoundException.class)
                .hasMessage("Activity with id 10 was not found in project 3");

        verify(activityRepository).findByIdAndProjectId(ACTIVITY_ID, PROJECT_ID);
        verify(activityRepository, never()).saveAndFlush(any());
        verify(activityRepository, never()).save(any());
        verifyNoMoreInteractions(activityRepository);
        verifyNoInteractions(projectRepository);
    }

    @Test
    void deleteRemovesActivityWhenItBelongsToProject() {
        Project project = project(PROJECT_ID);
        Activity existing = activity(ACTIVITY_ID, project, "Task", bd("100.00"), bd("10.00"), bd("5.00"),
                bd("10.00"), CREATED_AT, CREATED_AT);
        when(activityRepository.findByIdAndProjectId(ACTIVITY_ID, PROJECT_ID)).thenReturn(Optional.of(existing));

        activityService.delete(PROJECT_ID, ACTIVITY_ID);

        verify(activityRepository).findByIdAndProjectId(ACTIVITY_ID, PROJECT_ID);
        verify(activityRepository).delete(existing);
        verifyNoMoreInteractions(activityRepository);
        verifyNoInteractions(projectRepository);
    }

    @Test
    void deleteThrowsAndDoesNotDeleteWhenActivityDoesNotExist() {
        when(activityRepository.findByIdAndProjectId(ACTIVITY_ID, PROJECT_ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> activityService.delete(PROJECT_ID, ACTIVITY_ID))
                .isInstanceOf(ActivityNotFoundException.class)
                .hasMessage("Activity with id 10 was not found in project 3");

        verify(activityRepository).findByIdAndProjectId(ACTIVITY_ID, PROJECT_ID);
        verify(activityRepository, never()).delete(any());
        verifyNoMoreInteractions(activityRepository);
        verifyNoInteractions(projectRepository);
    }

    @Test
    void deleteThrowsWhenActivityBelongsToAnotherProject() {
        when(activityRepository.findByIdAndProjectId(ACTIVITY_ID, 999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> activityService.delete(999L, ACTIVITY_ID))
                .isInstanceOf(ActivityNotFoundException.class)
                .hasMessage("Activity with id 10 was not found in project 999");

        verify(activityRepository).findByIdAndProjectId(ACTIVITY_ID, 999L);
        verify(activityRepository, never()).delete(any());
        verifyNoMoreInteractions(activityRepository);
        verifyNoInteractions(projectRepository);
    }

    private static Project project(Long id) {
        Project project = new Project();
        project.setId(id);
        project.setName("Project " + id);
        project.setCutOffDate(LocalDate.of(2026, 6, 30));
        project.setCreatedAt(CREATED_AT);
        project.setUpdatedAt(CREATED_AT);
        return project;
    }

    private static Activity activity(Long id, Project project, String name, BigDecimal bac,
            BigDecimal plannedProgress, BigDecimal actualProgress, BigDecimal actualCost,
            Instant createdAt, Instant updatedAt) {
        Activity activity = new Activity();
        activity.setId(id);
        activity.setProject(project);
        activity.setName(name);
        activity.setBac(bac);
        activity.setPlannedProgressPercentage(plannedProgress);
        activity.setActualProgressPercentage(actualProgress);
        activity.setActualCost(actualCost);
        activity.setCreatedAt(createdAt);
        activity.setUpdatedAt(updatedAt);
        return activity;
    }

    private static BigDecimal bd(String value) {
        return new BigDecimal(value);
    }
}
