package com.portfolio.portfolio_api.controller;

import com.portfolio.portfolio_api.dto.request.ContactRequest;
import com.portfolio.portfolio_api.dto.request.ContactStatusRequest;
import com.portfolio.portfolio_api.dto.response.ContactMessageResponse;
import com.portfolio.portfolio_api.dto.response.ContactSubmissionResponse;
import com.portfolio.portfolio_api.dto.response.PagedResponse;
import com.portfolio.portfolio_api.entity.ContactStatus;
import com.portfolio.portfolio_api.service.ContactService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/contact")
public class ContactController {

    private static final ContactSubmissionResponse THANK_YOU =
            new ContactSubmissionResponse("Thanks for reaching out! I'll get back to you soon.");

    private final ContactService contactService;

    public ContactController(ContactService contactService) {
        this.contactService = contactService;
    }

    // ---------- Public ----------

    @PostMapping
    @ResponseStatus(HttpStatus.ACCEPTED)
    public ContactSubmissionResponse submit(
            @Valid @RequestBody ContactRequest request,
            HttpServletRequest httpRequest) {
        // Behind a reverse proxy, enable server.forward-headers-strategy so this is the real client IP.
        contactService.submit(request, httpRequest.getRemoteAddr());
        return THANK_YOU;
    }

    // ---------- Admin inbox ----------

    @GetMapping
    public PagedResponse<ContactMessageResponse> getAllMessages(
            @RequestParam(required = false) ContactStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String direction) {
        return contactService.getAllMessages(status, page, size, sortBy, direction);
    }

    @GetMapping("/{id}")
    public ContactMessageResponse getMessageById(@PathVariable Long id) {
        return contactService.getMessageById(id);
    }

    @PatchMapping("/{id}/status")
    public ContactMessageResponse updateStatus(
            @PathVariable Long id,
            @Valid @RequestBody ContactStatusRequest request) {
        return contactService.updateStatus(id, request.status());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteMessage(@PathVariable Long id) {
        contactService.deleteMessage(id);
    }
}
