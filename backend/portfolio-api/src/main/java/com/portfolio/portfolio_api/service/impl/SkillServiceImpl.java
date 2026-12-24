package com.portfolio.portfolio_api.service.impl;

import com.portfolio.portfolio_api.dto.SkillMapper;
import com.portfolio.portfolio_api.dto.request.SkillRequest;
import com.portfolio.portfolio_api.dto.response.PagedResponse;
import com.portfolio.portfolio_api.dto.response.SkillResponse;
import com.portfolio.portfolio_api.entity.Skill;
import com.portfolio.portfolio_api.entity.SkillCategory;
import com.portfolio.portfolio_api.exception.DuplicateResourceException;
import com.portfolio.portfolio_api.exception.ResourceNotFoundException;
import com.portfolio.portfolio_api.repository.SkillRepository;
import com.portfolio.portfolio_api.service.SkillService;
import com.portfolio.portfolio_api.util.PageRequestFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SkillServiceImpl implements SkillService {

    private static final List<String> ALLOWED_SORT_FIELDS =
            List.of("id", "name", "category", "proficiency", "yearsOfExperience", "createdAt");

    private final SkillRepository skillRepository;

    public SkillServiceImpl(SkillRepository skillRepository) {
        this.skillRepository = skillRepository;
    }

    @Override
    public PagedResponse<SkillResponse> getAllSkills(
            SkillCategory category,
            int page,
            int size,
            String sortBy,
            String direction) {

        Pageable pageable = PageRequestFactory.create(page, size, sortBy, direction, ALLOWED_SORT_FIELDS);

        Page<Skill> skills = category == null
                ? skillRepository.findAll(pageable)
                : skillRepository.findByCategory(category, pageable);

        return PagedResponse.from(skills.map(SkillMapper::toResponse));
    }

    @Override
    public SkillResponse getSkillById(Long id) {
        return SkillMapper.toResponse(findSkill(id));
    }

    @Override
    public SkillResponse createSkill(SkillRequest request) {
        String name = request.name().trim();
        if (skillRepository.existsByNameIgnoreCase(name)) {
            throw duplicateName(name);
        }
        Skill skill = SkillMapper.toEntity(request);
        return SkillMapper.toResponse(skillRepository.save(skill));
    }

    @Override
    public SkillResponse updateSkill(Long id, SkillRequest request) {
        Skill existing = findSkill(id);

        String name = request.name().trim();
        if (skillRepository.existsByNameIgnoreCaseAndIdNot(name, id)) {
            throw duplicateName(name);
        }

        SkillMapper.updateEntity(existing, request);
        return SkillMapper.toResponse(skillRepository.save(existing));
    }

    @Override
    public void deleteSkill(Long id) {
        skillRepository.delete(findSkill(id));
    }

    private Skill findSkill(Long id) {
        return skillRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Skill not found with id: " + id));
    }

    private static DuplicateResourceException duplicateName(String name) {
        return new DuplicateResourceException("A skill named '" + name + "' already exists");
    }
}
