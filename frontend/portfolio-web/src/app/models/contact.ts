// Matches ContactRequest in the Spring Boot API (POST /api/contact)
export interface ContactRequest {
  name: string;
  email: string;
  subject: string;
  message: string;
  /** Honeypot: hidden from humans, so it stays empty. Bots fill it in and the API silently drops them. */
  website: string;
}

// Matches ContactSubmissionResponse
export interface ContactSubmissionResponse {
  message: string;
}

// Matches ErrorResponse (every error the API returns has this shape)
export interface ApiError {
  status: number;
  error: string;
  message: string;
  path: string;
  fieldErrors?: Record<string, string>;
}

// Matches ContactMessageResponse / ContactStatus (admin inbox)
export type ContactStatus = 'NEW' | 'READ' | 'ARCHIVED';

export interface ContactMessage {
  id: number;
  name: string;
  email: string;
  subject: string | null;
  message: string;
  status: ContactStatus;
  createdAt: string;
}
