// Matches ProjectResponse from the Spring Boot API
export interface Project {
  id: number;
  title: string;
  description: string | null;
  technologies: string | null; // comma-separated, e.g. "Java, Spring Boot"
  githubUrl: string | null;
  liveUrl: string | null;
  imageUrl: string | null;
  createdAt: string;
}

// Body for POST / PUT /api/projects (matches ProjectRequest.java)
export type ProjectRequest = Omit<Project, 'id' | 'createdAt'>;
