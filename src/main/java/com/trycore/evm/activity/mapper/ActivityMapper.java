package com.trycore.evm.activity.mapper;

import org.springframework.stereotype.Component;

import com.trycore.evm.activity.dto.ActivityCreateRequest;
import com.trycore.evm.activity.dto.ActivityResponse;
import com.trycore.evm.activity.dto.ActivityUpdateRequest;
import com.trycore.evm.activity.entity.Activity;
import com.trycore.evm.project.entity.Project;

@Component
public class ActivityMapper {

    public Activity toEntity(ActivityCreateRequest request, Project project) {
        Activity activity = new Activity();
        activity.setProject(project);
        activity.setName(normalize(request.name()));
        activity.setBac(request.bac());
        activity.setPlannedProgressPercentage(request.plannedProgressPercentage());
        activity.setActualProgressPercentage(request.actualProgressPercentage());
        activity.setActualCost(request.actualCost());
        return activity;
    }

    public void updateEntity(ActivityUpdateRequest request, Activity activity) {
        activity.setName(normalize(request.name()));
        activity.setBac(request.bac());
        activity.setPlannedProgressPercentage(request.plannedProgressPercentage());
        activity.setActualProgressPercentage(request.actualProgressPercentage());
        activity.setActualCost(request.actualCost());
    }

    public ActivityResponse toResponse(Activity activity) {
        return new ActivityResponse(
                activity.getId(),
                activity.getProject().getId(),
                activity.getName(),
                activity.getBac(),
                activity.getPlannedProgressPercentage(),
                activity.getActualProgressPercentage(),
                activity.getActualCost(),
                activity.getCreatedAt(),
                activity.getUpdatedAt());
    }

    private String normalize(String value) {
        return value == null ? null : value.strip();
    }
}
