package com.portfolio.portfolio_api.service.impl;

import com.portfolio.portfolio_api.dto.request.ExperienceRequest;
import com.portfolio.portfolio_api.dto.response.ExperienceResponse;
import com.portfolio.portfolio_api.entity.EmploymentType;
import com.portfolio.portfolio_api.entity.Experience;
import com.portfolio.portfolio_api.exception.InvalidRequestException;
import com.portfolio.portfolio_api.exception.ResourceNotFoundException;
import com.portfolio.portfolio_api.repository.ExperienceRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ExperienceServiceImplTest {

    @Mock
    private ExperienceRepository experienceRepository;

    @InjectMocks
    private ExperienceServiceImpl experienceService;

    @Test
    void createExperienceTrimsAndSaves() {
        when(experienceRepository.save(any(Experience.class))).thenAnswer(invocation -> invocation.getArgument(0));

        ExperienceResponse result = experienceService.createExperience(request("  Acme  ", true, null));

        ArgumentCaptor<Experience> captor = ArgumentCaptor.forClass(Experience.class);
        verify(experienceRepository).save(captor.capture());
        assertThat(captor.getValue().getCompanyName()).isEqualTo("Acme");
        assertThat(result.currentlyWorking()).isTrue();
        assertThat(result.endDate()).isNull();
    }

    @Test
    void updateExperienceCanMarkCurrentJobAsFinished() {
        Experience existing = new Experience();
        existing.setId(1L);
        existing.setCurrentlyWorking(true);
        when(experienceRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(experienceRepository.save(existing)).thenReturn(existing);

        LocalDate end = LocalDate.of(2024, 6, 30);
        ExperienceResponse result = experienceService.updateExperience(1L, request("Acme", false, end));

        assertThat(result.currentlyWorking()).isFalse();
        assertThat(result.endDate()).isEqualTo(end);
    }

    @Test
    void updateExperienceThrowsWhenMissing() {
        when(experienceRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> experienceService.updateExperience(99L, request("Acme", true, null)))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Experience not found with id: 99");

        verify(experienceRepository, never()).save(any());
    }

    @Test
    void deleteExperienceThrowsWhenMissing() {
        when(experienceRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> experienceService.deleteExperience(99L))
                .isInstanceOf(ResourceNotFoundException.class);

        verify(experienceRepository, never()).delete(any());
    }

    @Test
    void getAllExperiencesRejectsUnknownSortField() {
        assertThatThrownBy(() -> experienceService.getAllExperiences(0, 10, "salary", "desc"))
                .isInstanceOf(InvalidRequestException.class)
                .hasMessageContaining("Invalid sort field 'salary'");

        verifyNoInteractions(experienceRepository);
    }

    private static ExperienceRequest request(String company, boolean current, LocalDate end) {
        return new ExperienceRequest(company, "Java Developer", EmploymentType.FULL_TIME, "Pune",
                LocalDate.of(2022, 1, 1), end, current, "Built APIs", "Java, Spring Boot");
    }
}
