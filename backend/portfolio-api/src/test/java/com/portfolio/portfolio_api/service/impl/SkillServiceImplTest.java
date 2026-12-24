package com.portfolio.portfolio_api.service.impl;

import com.portfolio.portfolio_api.dto.request.SkillRequest;
import com.portfolio.portfolio_api.dto.response.PagedResponse;
import com.portfolio.portfolio_api.dto.response.SkillResponse;
import com.portfolio.portfolio_api.entity.Skill;
import com.portfolio.portfolio_api.entity.SkillCategory;
import com.portfolio.portfolio_api.exception.DuplicateResourceException;
import com.portfolio.portfolio_api.exception.InvalidRequestException;
import com.portfolio.portfolio_api.exception.ResourceNotFoundException;
import com.portfolio.portfolio_api.repository.SkillRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SkillServiceImplTest {

    @Mock
    private SkillRepository skillRepository;

    @InjectMocks
    private SkillServiceImpl skillService;

    @Test
    void getAllSkillsWithoutCategoryUsesFindAll() {
        Pageable pageable = PageRequest.of(0, 20, Sort.by("name").ascending());
        when(skillRepository.findAll(pageable))
                .thenReturn(new PageImpl<>(List.of(skill(1L, "Java")), pageable, 1));

        PagedResponse<SkillResponse> result = skillService.getAllSkills(null, 0, 20, "name", "asc");

        assertThat(result.content()).extracting(SkillResponse::name).containsExactly("Java");
        verify(skillRepository, never()).findByCategory(any(), any());
    }

    @Test
    void getAllSkillsWithCategoryFiltersByCategory() {
        Pageable pageable = PageRequest.of(0, 20, Sort.by("proficiency").descending());
        when(skillRepository.findByCategory(SkillCategory.BACKEND, pageable))
                .thenReturn(new PageImpl<>(List.of(skill(1L, "Java")), pageable, 1));

        PagedResponse<SkillResponse> result =
                skillService.getAllSkills(SkillCategory.BACKEND, 0, 20, "proficiency", "desc");

        assertThat(result.totalElements()).isEqualTo(1);
        verify(skillRepository, never()).findAll(any(Pageable.class));
    }

    @Test
    void getAllSkillsRejectsUnknownSortField() {
        assertThatThrownBy(() -> skillService.getAllSkills(null, 0, 20, "title", "asc"))
                .isInstanceOf(InvalidRequestException.class)
                .hasMessageContaining("Invalid sort field 'title'");

        verifyNoInteractions(skillRepository);
    }

    @Test
    void createSkillTrimsNameAndSaves() {
        when(skillRepository.existsByNameIgnoreCase("Java")).thenReturn(false);
        when(skillRepository.save(any(Skill.class))).thenAnswer(invocation -> invocation.getArgument(0));

        SkillResponse result = skillService.createSkill(request("  Java  "));

        ArgumentCaptor<Skill> captor = ArgumentCaptor.forClass(Skill.class);
        verify(skillRepository).save(captor.capture());
        assertThat(captor.getValue().getName()).isEqualTo("Java");
        assertThat(result.category()).isEqualTo(SkillCategory.BACKEND);
    }

    @Test
    void createSkillRejectsDuplicateName() {
        when(skillRepository.existsByNameIgnoreCase("java")).thenReturn(true);

        assertThatThrownBy(() -> skillService.createSkill(request("java")))
                .isInstanceOf(DuplicateResourceException.class)
                .hasMessage("A skill named 'java' already exists");

        verify(skillRepository, never()).save(any());
    }

    @Test
    void updateSkillAllowsKeepingItsOwnName() {
        Skill existing = skill(1L, "Java");
        when(skillRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(skillRepository.existsByNameIgnoreCaseAndIdNot("Java", 1L)).thenReturn(false);
        when(skillRepository.save(existing)).thenReturn(existing);

        SkillResponse result = skillService.updateSkill(1L,
                new SkillRequest("Java", SkillCategory.BACKEND, 4, 5));

        assertThat(result.proficiency()).isEqualTo(4);
        assertThat(result.yearsOfExperience()).isEqualTo(5);
    }

    @Test
    void updateSkillRejectsNameOfAnotherSkill() {
        when(skillRepository.findById(1L)).thenReturn(Optional.of(skill(1L, "Java")));
        when(skillRepository.existsByNameIgnoreCaseAndIdNot("Python", 1L)).thenReturn(true);

        assertThatThrownBy(() -> skillService.updateSkill(1L, request("Python")))
                .isInstanceOf(DuplicateResourceException.class);

        verify(skillRepository, never()).save(any());
    }

    @Test
    void getSkillByIdThrowsWhenMissing() {
        when(skillRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> skillService.getSkillById(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Skill not found with id: 99");
    }

    @Test
    void deleteSkillDeletesExisting() {
        Skill existing = skill(1L, "Java");
        when(skillRepository.findById(1L)).thenReturn(Optional.of(existing));

        skillService.deleteSkill(1L);

        verify(skillRepository).delete(existing);
    }

    @Test
    void deleteSkillThrowsWhenMissing() {
        when(skillRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> skillService.deleteSkill(99L))
                .isInstanceOf(ResourceNotFoundException.class);

        verify(skillRepository, never()).delete(any());
    }

    private static SkillRequest request(String name) {
        return new SkillRequest(name, SkillCategory.BACKEND, 5, 3);
    }

    private static Skill skill(Long id, String name) {
        Skill skill = new Skill();
        skill.setId(id);
        skill.setName(name);
        skill.setCategory(SkillCategory.BACKEND);
        skill.setProficiency(5);
        skill.setYearsOfExperience(3);
        return skill;
    }
}
