package com.trycore.evm.dashboard.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.trycore.evm.activity.entity.Activity;
import com.trycore.evm.activity.repository.ActivityRepository;
import com.trycore.evm.dashboard.dto.ActivityEvmResponse;
import com.trycore.evm.dashboard.dto.ProjectDashboardResponse;
import com.trycore.evm.dashboard.dto.ProjectDashboardResponse.ProjectSummary;
import com.trycore.evm.evm.dto.EvmMetricsResponse;
import com.trycore.evm.evm.service.EvmService;
import com.trycore.evm.project.entity.Project;
import com.trycore.evm.project.exception.ProjectNotFoundException;
import com.trycore.evm.project.repository.ProjectRepository;

@Service
public class DashboardService {

    private final ProjectRepository projectRepository;
    private final ActivityRepository activityRepository;
    private final EvmService evmService;

    public DashboardService(ProjectRepository projectRepository, ActivityRepository activityRepository,
            EvmService evmService) {
        this.projectRepository = projectRepository;
        this.activityRepository = activityRepository;
        this.evmService = evmService;
    }

    @Transactional(readOnly = true)
    public ProjectDashboardResponse getDashboard(Long projectId) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ProjectNotFoundException(projectId));
        List<Activity> activities = activityRepository.findAllByProjectIdOrderByIdAsc(projectId);
        List<ActivityEvmResponse> activityMetrics = activities.stream()
                .map(this::toActivityEvm)
                .toList();
        EvmMetricsResponse summary = evmService.consolidate(activities);
        return new ProjectDashboardResponse(toSummary(project), summary, activityMetrics);
    }

    private ActivityEvmResponse toActivityEvm(Activity activity) {
        EvmMetricsResponse metrics = evmService.calculateForActivity(activity);
        return new ActivityEvmResponse(
                activity.getId(),
                activity.getProject().getId(),
                activity.getName(),
                activity.getBac(),
                activity.getPlannedProgressPercentage(),
                activity.getActualProgressPercentage(),
                activity.getActualCost(),
                metrics.pv(),
                metrics.ev(),
                metrics.cv(),
                metrics.sv(),
                metrics.cpi(),
                metrics.spi(),
                metrics.eac(),
                metrics.vac(),
                metrics.costStatus(),
                metrics.scheduleStatus());
    }

    private ProjectSummary toSummary(Project project) {
        return new ProjectSummary(project.getId(), project.getName(), project.getDescription(),
                project.getCutOffDate());
    }
}
