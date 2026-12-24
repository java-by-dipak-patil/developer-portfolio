package com.portfolio.portfolio_api.repository;

import com.portfolio.portfolio_api.entity.Certification;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CertificationRepository extends JpaRepository<Certification, Long> {
}
