package com.portfolio.portfolio_api.controller;

import com.portfolio.portfolio_api.dto.request.ExperienceRequest;
import com.portfolio.portfolio_api.dto.response.ExperienceResponse;
import com.portfolio.portfolio_api.dto.response.PagedResponse;
import com.portfolio.portfolio_api.service.ExperienceService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/experience")
public class ExperienceController {

    private final ExperienceService experienceService;

    public ExperienceController(ExperienceService experienceService) {
        this.experienceService = experienceService;
    }

    // Newest first by default, as on a CV
    @GetMapping
    public PagedResponse<ExperienceResponse> getAllExperiences(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "startDate") String sortBy,
            @RequestParam(defaultValue = "desc") String direction) {
        return experienceService.getAllExperiences(page, size, sortBy, direction);
    }

    @GetMapping("/{id}")
    public ExperienceResponse getExperienceById(@PathVariable Long id) {
        return experienceService.getExperienceById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ExperienceResponse createExperience(@Valid @RequestBody ExperienceRequest request) {
        return experienceService.createExperience(request);
    }

    @PutMapping("/{id}")
    public ExperienceResponse updateExperience(
            @PathVariable Long id,
            @Valid @RequestBody ExperienceRequest request) {
        return experienceService.updateExperience(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteExperience(@PathVariable Long id) {
        experienceService.deleteExperience(id);
    }
}
