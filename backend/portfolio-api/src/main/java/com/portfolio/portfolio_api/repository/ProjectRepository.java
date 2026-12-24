package com.portfolio.portfolio_api.repository;

import com.portfolio.portfolio_api.entity.Project;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProjectRepository extends JpaRepository<Project, Long> {
}
