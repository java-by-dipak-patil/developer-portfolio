package com.portfolio.portfolio_api.controller;

import com.portfolio.portfolio_api.dto.request.EducationRequest;
import com.portfolio.portfolio_api.dto.response.EducationResponse;
import com.portfolio.portfolio_api.dto.response.PagedResponse;
import com.portfolio.portfolio_api.service.EducationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/education")
public class EducationController {

    private final EducationService educationService;

    public EducationController(EducationService educationService) {
        this.educationService = educationService;
    }

    // Newest first by default, as on a CV
    @GetMapping
    public PagedResponse<EducationResponse> getAllEducations(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "startDate") String sortBy,
            @RequestParam(defaultValue = "desc") String direction) {
        return educationService.getAllEducations(page, size, sortBy, direction);
    }

    @GetMapping("/{id}")
    public EducationResponse getEducationById(@PathVariable Long id) {
        return educationService.getEducationById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EducationResponse createEducation(@Valid @RequestBody EducationRequest request) {
        return educationService.createEducation(request);
    }

    @PutMapping("/{id}")
    public EducationResponse updateEducation(
            @PathVariable Long id,
            @Valid @RequestBody EducationRequest request) {
        return educationService.updateEducation(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteEducation(@PathVariable Long id) {
        educationService.deleteEducation(id);
    }
}
