package com.portfolio.portfolio_api.dto.response;

/**
 * What the public sees after submitting the contact form. Deliberately reveals
 * nothing (no id, no stored data) so it's identical for real and honeypot submissions.
 */
public record ContactSubmissionResponse(String message) {
}
