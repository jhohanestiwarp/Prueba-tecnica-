package com.trycore.evm.project.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.trycore.evm.project.entity.Project;

public interface ProjectRepository extends JpaRepository<Project, Long> {
}
