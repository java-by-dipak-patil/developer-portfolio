package com.portfolio.portfolio_api.dto;

import com.portfolio.portfolio_api.dto.request.ContactRequest;
import com.portfolio.portfolio_api.dto.response.ContactMessageResponse;
import com.portfolio.portfolio_api.entity.ContactMessage;

public class ContactMessageMapper {

    public static ContactMessage toEntity(ContactRequest request) {
        ContactMessage contactMessage = new ContactMessage();
        contactMessage.setName(request.name().trim());
        contactMessage.setEmail(request.email().trim());
        contactMessage.setSubject(request.subject() == null ? null : request.subject().trim());
        contactMessage.setMessage(request.message().trim());
        return contactMessage;
    }

    public static ContactMessageResponse toResponse(ContactMessage contactMessage) {
        return new ContactMessageResponse(
                contactMessage.getId(),
                contactMessage.getName(),
                contactMessage.getEmail(),
                contactMessage.getSubject(),
                contactMessage.getMessage(),
                contactMessage.getStatus(),
                contactMessage.getCreatedAt(),
                contactMessage.getUpdatedAt()
        );
    }
}
