package com.trycore.evm.activity.exception;

public class ActivityNotFoundException extends RuntimeException {

    public ActivityNotFoundException(Long projectId, Long activityId) {
        super("Activity with id " + activityId + " was not found in project " + projectId);
    }
}
