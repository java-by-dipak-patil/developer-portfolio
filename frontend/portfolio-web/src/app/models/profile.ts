// Matches ProfileResponse from the Spring Boot API (GET /api/profile)
export interface Profile {
  fullName: string;
  headline: string;
  bio: string | null;
  location: string | null;
  email: string | null;
  photoUrl: string | null;
  resumeUrl: string | null;
  githubUrl: string | null;
  linkedinUrl: string | null;
  websiteUrl: string | null;
  updatedAt: string;
}

// Body for PUT /api/profile (matches ProfileRequest.java)
export type ProfileRequest = Omit<Profile, 'updatedAt'>;
