package com.portfolio.portfolio_api.service;

import com.portfolio.portfolio_api.dto.request.ContactRequest;
import com.portfolio.portfolio_api.dto.response.ContactMessageResponse;
import com.portfolio.portfolio_api.dto.response.PagedResponse;
import com.portfolio.portfolio_api.entity.ContactStatus;

public interface ContactService {

    /** Public: stores a message unless it trips the honeypot. Rate-limited per client. */
    void submit(ContactRequest request, String clientKey);

    PagedResponse<ContactMessageResponse> getAllMessages(
            ContactStatus status,
            int page,
            int size,
            String sortBy,
            String direction
    );

    ContactMessageResponse getMessageById(Long id);

    ContactMessageResponse updateStatus(Long id, ContactStatus status);

    void deleteMessage(Long id);
}
