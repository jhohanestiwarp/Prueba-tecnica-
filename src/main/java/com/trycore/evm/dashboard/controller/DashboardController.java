package com.trycore.evm.dashboard.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.trycore.evm.dashboard.dto.ProjectDashboardResponse;
import com.trycore.evm.dashboard.service.DashboardService;
import com.trycore.evm.shared.response.ApiErrorResponse;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

@Tag(name = "Dashboard", description = "Consolidated Earned Value Management metrics for a project")
@RestController
@RequestMapping("/api/projects/{projectId}/dashboard")
public class DashboardController {

    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @Operation(summary = "Get the EVM dashboard for a project",
            description = "Returns the project summary, consolidated EVM metrics and per-activity EVM metrics.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Dashboard retrieved"),
            @ApiResponse(responseCode = "404", description = "Project not found",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    @GetMapping
    public ProjectDashboardResponse getDashboard(@PathVariable Long projectId) {
        return dashboardService.getDashboard(projectId);
    }
}
