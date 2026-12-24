package com.portfolio.portfolio_api.repository;

import com.portfolio.portfolio_api.entity.Education;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EducationRepository extends JpaRepository<Education, Long> {
}
