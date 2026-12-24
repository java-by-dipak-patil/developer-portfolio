package com.portfolio.portfolio_api.repository;

import com.portfolio.portfolio_api.entity.Experience;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ExperienceRepository extends JpaRepository<Experience, Long> {
}
