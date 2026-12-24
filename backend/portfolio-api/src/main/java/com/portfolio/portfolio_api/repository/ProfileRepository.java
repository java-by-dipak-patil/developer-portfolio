package com.portfolio.portfolio_api.repository;

import com.portfolio.portfolio_api.entity.Profile;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProfileRepository extends JpaRepository<Profile, Long> {
}
