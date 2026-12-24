package com.portfolio.portfolio_api.repository;

import com.portfolio.portfolio_api.entity.Skill;
import com.portfolio.portfolio_api.entity.SkillCategory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SkillRepository extends JpaRepository<Skill, Long> {

    Page<Skill> findByCategory(SkillCategory category, Pageable pageable);

    boolean existsByNameIgnoreCase(String name);

    // For updates: is the name taken by a *different* skill?
    boolean existsByNameIgnoreCaseAndIdNot(String name, Long id);
}
