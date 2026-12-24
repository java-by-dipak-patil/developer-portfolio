package com.portfolio.portfolio_api.repository;

import com.portfolio.portfolio_api.entity.ContactMessage;
import com.portfolio.portfolio_api.entity.ContactStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ContactMessageRepository extends JpaRepository<ContactMessage, Long> {

    Page<ContactMessage> findByStatus(ContactStatus status, Pageable pageable);
}
