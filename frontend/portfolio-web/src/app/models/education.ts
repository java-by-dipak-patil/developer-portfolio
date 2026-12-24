// Matches EducationResponse from the Spring Boot API
export interface Education {
  id: number;
  institution: string;
  degree: string;
  specialization: string | null;
  startDate: string; // "2016-07-01"
  endDate: string | null; // null while currentlyStudying
  currentlyStudying: boolean;
  grade: string | null; // free text: "8.5 CGPA", "First Class"
  description: string | null;
}

// Body for POST / PUT /api/education (matches EducationRequest.java)
export type EducationRequest = Omit<Education, 'id'>;
