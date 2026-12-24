package com.portfolio.portfolio_api.service.impl;

import com.portfolio.portfolio_api.dto.ContactMessageMapper;
import com.portfolio.portfolio_api.dto.request.ContactRequest;
import com.portfolio.portfolio_api.dto.response.ContactMessageResponse;
import com.portfolio.portfolio_api.dto.response.PagedResponse;
import com.portfolio.portfolio_api.entity.ContactMessage;
import com.portfolio.portfolio_api.entity.ContactStatus;
import com.portfolio.portfolio_api.exception.ResourceNotFoundException;
import com.portfolio.portfolio_api.repository.ContactMessageRepository;
import com.portfolio.portfolio_api.service.ContactService;
import com.portfolio.portfolio_api.util.PageRequestFactory;
import com.portfolio.portfolio_api.util.RateLimiter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ContactServiceImpl implements ContactService {

    private static final Logger log = LoggerFactory.getLogger(ContactServiceImpl.class);

    private static final List<String> ALLOWED_SORT_FIELDS = List.of("id", "createdAt", "status", "name");

    private final ContactMessageRepository contactMessageRepository;
    private final RateLimiter rateLimiter;

    public ContactServiceImpl(
            ContactMessageRepository contactMessageRepository,
            @Qualifier("contactRateLimiter") RateLimiter rateLimiter) {
        this.contactMessageRepository = contactMessageRepository;
        this.rateLimiter = rateLimiter;
    }

    @Override
    public void submit(ContactRequest request, String clientKey) {
        rateLimiter.checkAndRecord(clientKey);

        if (request.looksLikeSpam()) {
            // Pretend it worked so the bot learns nothing.
            log.info("Dropped contact form submission that filled the honeypot field");
            return;
        }
        contactMessageRepository.save(ContactMessageMapper.toEntity(request));
    }

    @Override
    public PagedResponse<ContactMessageResponse> getAllMessages(
            ContactStatus status,
            int page,
            int size,
            String sortBy,
            String direction) {

        Pageable pageable = PageRequestFactory.create(page, size, sortBy, direction, ALLOWED_SORT_FIELDS);

        Page<ContactMessage> messages = status == null
                ? contactMessageRepository.findAll(pageable)
                : contactMessageRepository.findByStatus(status, pageable);

        return PagedResponse.from(messages.map(ContactMessageMapper::toResponse));
    }

    @Override
    public ContactMessageResponse getMessageById(Long id) {
        return ContactMessageMapper.toResponse(findMessage(id));
    }

    @Override
    public ContactMessageResponse updateStatus(Long id, ContactStatus status) {
        ContactMessage message = findMessage(id);
        message.setStatus(status);
        return ContactMessageMapper.toResponse(contactMessageRepository.save(message));
    }

    @Override
    public void deleteMessage(Long id) {
        contactMessageRepository.delete(findMessage(id));
    }

    private ContactMessage findMessage(Long id) {
        return contactMessageRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Contact message not found with id: " + id));
    }
}
