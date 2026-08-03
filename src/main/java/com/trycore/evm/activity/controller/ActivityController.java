package com.trycore.evm.activity.controller;

import java.net.URI;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.trycore.evm.activity.dto.ActivityCreateRequest;
import com.trycore.evm.activity.dto.ActivityResponse;
import com.trycore.evm.activity.dto.ActivityUpdateRequest;
import com.trycore.evm.activity.service.ActivityService;
import com.trycore.evm.shared.response.ApiErrorResponse;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@Tag(name = "Activities", description = "CRUD operations for activities within a project")
@RestController
@RequestMapping("/api/projects/{projectId}/activities")
public class ActivityController {

    private final ActivityService activityService;

    public ActivityController(ActivityService activityService) {
        this.activityService = activityService;
    }

    @Operation(summary = "Create an activity in a project")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Activity created"),
            @ApiResponse(responseCode = "400", description = "Validation error",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Project not found",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    @PostMapping
    public ResponseEntity<ActivityResponse> create(@PathVariable Long projectId,
            @Valid @RequestBody ActivityCreateRequest request) {
        ActivityResponse response = activityService.create(projectId, request);
        URI location = URI.create("/api/projects/" + projectId + "/activities/" + response.id());
        return ResponseEntity.created(location).body(response);
    }

    @Operation(summary = "List all activities of a project")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Activities retrieved"),
            @ApiResponse(responseCode = "404", description = "Project not found",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    @GetMapping
    public List<ActivityResponse> findAll(@PathVariable Long projectId) {
        return activityService.findAll(projectId);
    }

    @Operation(summary = "Get an activity by id")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Activity retrieved"),
            @ApiResponse(responseCode = "404", description = "Activity or project not found",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    @GetMapping("/{activityId}")
    public ActivityResponse findById(@PathVariable Long projectId, @PathVariable Long activityId) {
        return activityService.findById(projectId, activityId);
    }

    @Operation(summary = "Update an activity")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Activity updated"),
            @ApiResponse(responseCode = "400", description = "Validation error",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Activity or project not found",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    @PutMapping("/{activityId}")
    public ActivityResponse update(@PathVariable Long projectId, @PathVariable Long activityId,
            @Valid @RequestBody ActivityUpdateRequest request) {
        return activityService.update(projectId, activityId, request);
    }

    @Operation(summary = "Delete an activity")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Activity deleted"),
            @ApiResponse(responseCode = "404", description = "Activity or project not found",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    @DeleteMapping("/{activityId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long projectId, @PathVariable Long activityId) {
        activityService.delete(projectId, activityId);
    }
}
