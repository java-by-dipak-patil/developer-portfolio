// Matches ExperienceResponse / EmploymentType from the Spring Boot API
export type EmploymentType = 'FULL_TIME' | 'PART_TIME' | 'CONTRACT' | 'FREELANCE' | 'INTERNSHIP';

export interface Experience {
  id: number;
  companyName: string;
  jobTitle: string;
  employmentType: EmploymentType;
  location: string | null;
  startDate: string; // "2022-01-10"
  endDate: string | null; // null while currentlyWorking
  currentlyWorking: boolean;
  description: string | null;
  technologies: string | null; // comma-separated
}

// Body for POST / PUT /api/experience (matches ExperienceRequest.java)
export type ExperienceRequest = Omit<Experience, 'id'>;
