package com.trycore.evm.project.mapper;

import org.springframework.stereotype.Component;

import com.trycore.evm.project.dto.ProjectCreateRequest;
import com.trycore.evm.project.dto.ProjectResponse;
import com.trycore.evm.project.dto.ProjectUpdateRequest;
import com.trycore.evm.project.entity.Project;

@Component
public class ProjectMapper {

    public Project toEntity(ProjectCreateRequest request) {
        Project project = new Project();
        project.setName(normalize(request.name()));
        project.setDescription(normalize(request.description()));
        project.setCutOffDate(request.cutOffDate());
        return project;
    }

    public void updateEntity(ProjectUpdateRequest request, Project project) {
        project.setName(normalize(request.name()));
        project.setDescription(normalize(request.description()));
        project.setCutOffDate(request.cutOffDate());
    }

    public ProjectResponse toResponse(Project project) {
        return new ProjectResponse(
                project.getId(),
                project.getName(),
                project.getDescription(),
                project.getCutOffDate(),
                project.getCreatedAt(),
                project.getUpdatedAt());
    }

    private String normalize(String value) {
        return value == null ? null : value.strip();
    }
}
