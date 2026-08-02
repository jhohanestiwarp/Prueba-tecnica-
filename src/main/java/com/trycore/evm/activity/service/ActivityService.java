package com.trycore.evm.activity.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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

@Service
public class ActivityService {

    private final ActivityRepository activityRepository;
    private final ProjectRepository projectRepository;
    private final ActivityMapper activityMapper;

    public ActivityService(ActivityRepository activityRepository, ProjectRepository projectRepository,
            ActivityMapper activityMapper) {
        this.activityRepository = activityRepository;
        this.projectRepository = projectRepository;
        this.activityMapper = activityMapper;
    }

    @Transactional
    public ActivityResponse create(Long projectId, ActivityCreateRequest request) {
        Project project = getExistingProject(projectId);
        Activity activity = activityMapper.toEntity(request, project);
        Activity saved = activityRepository.save(activity);
        return activityMapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<ActivityResponse> findAll(Long projectId) {
        ensureProjectExists(projectId);
        return activityRepository.findAllByProjectIdOrderByIdAsc(projectId).stream()
                .map(activityMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public ActivityResponse findById(Long projectId, Long activityId) {
        Activity activity = getExistingActivity(projectId, activityId);
        return activityMapper.toResponse(activity);
    }

    @Transactional
    public ActivityResponse update(Long projectId, Long activityId, ActivityUpdateRequest request) {
        Activity activity = getExistingActivity(projectId, activityId);
        activityMapper.updateEntity(request, activity);
        Activity saved = activityRepository.saveAndFlush(activity);
        return activityMapper.toResponse(saved);
    }

    @Transactional
    public void delete(Long projectId, Long activityId) {
        Activity activity = getExistingActivity(projectId, activityId);
        activityRepository.delete(activity);
    }

    private Project getExistingProject(Long projectId) {
        return projectRepository.findById(projectId)
                .orElseThrow(() -> new ProjectNotFoundException(projectId));
    }

    private void ensureProjectExists(Long projectId) {
        if (!projectRepository.existsById(projectId)) {
            throw new ProjectNotFoundException(projectId);
        }
    }

    private Activity getExistingActivity(Long projectId, Long activityId) {
        return activityRepository.findByIdAndProjectId(activityId, projectId)
                .orElseThrow(() -> new ActivityNotFoundException(projectId, activityId));
    }
}
