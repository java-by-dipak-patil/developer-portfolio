// Matches TokenResponse from POST /api/auth/login
export interface TokenResponse {
  accessToken: string;
  tokenType: 'Bearer';
  expiresIn: number; // seconds
}
