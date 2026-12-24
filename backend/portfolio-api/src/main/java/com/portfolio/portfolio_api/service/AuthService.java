package com.portfolio.portfolio_api.service;

import com.portfolio.portfolio_api.dto.request.LoginRequest;
import com.portfolio.portfolio_api.dto.response.TokenResponse;

public interface AuthService {

    /** Verifies credentials and returns a JWT. Rate-limited per client. */
    TokenResponse login(LoginRequest request, String clientKey);
}
