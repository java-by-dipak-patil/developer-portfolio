package com.portfolio.portfolio_api.controller;

import com.portfolio.portfolio_api.dto.request.CertificationRequest;
import com.portfolio.portfolio_api.dto.response.CertificationResponse;
import com.portfolio.portfolio_api.dto.response.PagedResponse;
import com.portfolio.portfolio_api.service.CertificationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/certifications")
public class CertificationController {

    private final CertificationService certificationService;

    public CertificationController(CertificationService certificationService) {
        this.certificationService = certificationService;
    }

    // Most recently earned first by default
    @GetMapping
    public PagedResponse<CertificationResponse> getAllCertifications(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "issueDate") String sortBy,
            @RequestParam(defaultValue = "desc") String direction) {
        return certificationService.getAllCertifications(page, size, sortBy, direction);
    }

    @GetMapping("/{id}")
    public CertificationResponse getCertificationById(@PathVariable Long id) {
        return certificationService.getCertificationById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CertificationResponse createCertification(@Valid @RequestBody CertificationRequest request) {
        return certificationService.createCertification(request);
    }

    @PutMapping("/{id}")
    public CertificationResponse updateCertification(
            @PathVariable Long id,
            @Valid @RequestBody CertificationRequest request) {
        return certificationService.updateCertification(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteCertification(@PathVariable Long id) {
        certificationService.deleteCertification(id);
    }
}
