package com.trycore.evm.project.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.trycore.evm.project.dto.ProjectCreateRequest;
import com.trycore.evm.project.dto.ProjectResponse;
import com.trycore.evm.project.dto.ProjectUpdateRequest;
import com.trycore.evm.project.entity.Project;
import com.trycore.evm.project.exception.ProjectNotFoundException;
import com.trycore.evm.project.mapper.ProjectMapper;
import com.trycore.evm.project.repository.ProjectRepository;

@Service
public class ProjectService {

    private final ProjectRepository projectRepository;
    private final ProjectMapper projectMapper;

    public ProjectService(ProjectRepository projectRepository, ProjectMapper projectMapper) {
        this.projectRepository = projectRepository;
        this.projectMapper = projectMapper;
    }

    @Transactional
    public ProjectResponse create(ProjectCreateRequest request) {
        Project project = projectMapper.toEntity(request);
        Project saved = projectRepository.save(project);
        return projectMapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<ProjectResponse> findAll() {
        return projectRepository.findAll().stream()
                .map(projectMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public ProjectResponse findById(Long id) {
        Project project = getExisting(id);
        return projectMapper.toResponse(project);
    }

    @Transactional
    public ProjectResponse update(Long id, ProjectUpdateRequest request) {
        Project project = getExisting(id);
        projectMapper.updateEntity(request, project);
        // saveAndFlush forces @PreUpdate before mapping, so the response carries the new updatedAt.
        Project saved = projectRepository.saveAndFlush(project);
        return projectMapper.toResponse(saved);
    }

    @Transactional
    public void delete(Long id) {
        Project project = getExisting(id);
        projectRepository.delete(project);
    }

    private Project getExisting(Long id) {
        return projectRepository.findById(id)
                .orElseThrow(() -> new ProjectNotFoundException(id));
    }
}
