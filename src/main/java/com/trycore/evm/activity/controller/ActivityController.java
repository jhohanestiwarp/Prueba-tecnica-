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

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/projects/{projectId}/activities")
public class ActivityController {

    private final ActivityService activityService;

    public ActivityController(ActivityService activityService) {
        this.activityService = activityService;
    }

    @PostMapping
    public ResponseEntity<ActivityResponse> create(@PathVariable Long projectId,
            @Valid @RequestBody ActivityCreateRequest request) {
        ActivityResponse response = activityService.create(projectId, request);
        URI location = URI.create("/api/projects/" + projectId + "/activities/" + response.id());
        return ResponseEntity.created(location).body(response);
    }

    @GetMapping
    public List<ActivityResponse> findAll(@PathVariable Long projectId) {
        return activityService.findAll(projectId);
    }

    @GetMapping("/{activityId}")
    public ActivityResponse findById(@PathVariable Long projectId, @PathVariable Long activityId) {
        return activityService.findById(projectId, activityId);
    }

    @PutMapping("/{activityId}")
    public ActivityResponse update(@PathVariable Long projectId, @PathVariable Long activityId,
            @Valid @RequestBody ActivityUpdateRequest request) {
        return activityService.update(projectId, activityId, request);
    }

    @DeleteMapping("/{activityId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long projectId, @PathVariable Long activityId) {
        activityService.delete(projectId, activityId);
    }
}
