package com.portfolio.portfolio_api.util;

import com.portfolio.portfolio_api.exception.InvalidRequestException;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.util.Collection;

/**
 * Validates pagination/sorting query parameters and builds a {@link Pageable}.
 * Shared by all list endpoints so the rules and error messages stay consistent.
 */
public final class PageRequestFactory {

    public static final int MAX_PAGE_SIZE = 100;

    private PageRequestFactory() {
    }

    public static Pageable create(
            int page,
            int size,
            String sortBy,
            String direction,
            Collection<String> allowedSortFields) {

        if (page < 0) {
            throw new InvalidRequestException("Page must be 0 or greater");
        }
        if (size < 1 || size > MAX_PAGE_SIZE) {
            throw new InvalidRequestException("Size must be between 1 and " + MAX_PAGE_SIZE);
        }
        if (!allowedSortFields.contains(sortBy)) {
            throw new InvalidRequestException(
                    "Invalid sort field '" + sortBy + "'. Allowed: " + allowedSortFields);
        }
        if (!direction.equalsIgnoreCase("asc") && !direction.equalsIgnoreCase("desc")) {
            throw new InvalidRequestException("Direction must be 'asc' or 'desc'");
        }

        Sort sort = direction.equalsIgnoreCase("desc")
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();

        return PageRequest.of(page, size, sort);
    }
}
