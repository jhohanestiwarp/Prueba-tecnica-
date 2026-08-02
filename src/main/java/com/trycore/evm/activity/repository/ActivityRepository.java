package com.trycore.evm.activity.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.trycore.evm.activity.entity.Activity;

public interface ActivityRepository extends JpaRepository<Activity, Long> {

    List<Activity> findAllByProjectIdOrderByIdAsc(Long projectId);

    Optional<Activity> findByIdAndProjectId(Long activityId, Long projectId);
}
