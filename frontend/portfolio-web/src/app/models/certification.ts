// Matches CertificationResponse from the Spring Boot API
export interface Certification {
  id: number;
  certificationName: string;
  issuingOrganization: string;
  issueDate: string; // "2024-03-15"
  expiryDate: string | null; // null = never expires
  expired: boolean; // calculated by the API
  credentialId: string | null;
  credentialUrl: string | null;
}

// Body for POST / PUT /api/certifications (matches CertificationRequest.java)
export type CertificationRequest = Omit<Certification, 'id' | 'expired'>;
