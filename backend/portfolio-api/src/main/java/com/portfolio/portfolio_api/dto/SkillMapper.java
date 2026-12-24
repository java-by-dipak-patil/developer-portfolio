package com.portfolio.portfolio_api.dto;

import com.portfolio.portfolio_api.dto.request.SkillRequest;
import com.portfolio.portfolio_api.dto.response.SkillResponse;
import com.portfolio.portfolio_api.entity.Skill;

public class SkillMapper {

    public static Skill toEntity(SkillRequest request) {
        Skill skill = new Skill();
        updateEntity(skill, request);
        return skill;
    }

    public static void updateEntity(Skill skill, SkillRequest request) {
        skill.setName(request.name().trim());
        skill.setCategory(request.category());
        skill.setProficiency(request.proficiency());
        skill.setYearsOfExperience(request.yearsOfExperience());
    }

    public static SkillResponse toResponse(Skill skill) {
        return new SkillResponse(
                skill.getId(),
                skill.getName(),
                skill.getCategory(),
                skill.getProficiency(),
                skill.getYearsOfExperience(),
                skill.getCreatedAt(),
                skill.getUpdatedAt()
        );
    }
}
