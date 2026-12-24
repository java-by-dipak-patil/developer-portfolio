// Matches SkillResponse / SkillCategory from the Spring Boot API
export type SkillCategory = 'BACKEND' | 'FRONTEND' | 'DATABASE' | 'CLOUD' | 'DEVOPS' | 'TOOLS';

export interface Skill {
  id: number;
  name: string;
  category: SkillCategory;
  proficiency: number; // 1-5
  yearsOfExperience: number | null;
}

// Body for POST / PUT /api/skills (matches SkillRequest.java)
export interface SkillRequest {
  name: string;
  category: SkillCategory;
  proficiency: number;
  yearsOfExperience: number | null;
}
