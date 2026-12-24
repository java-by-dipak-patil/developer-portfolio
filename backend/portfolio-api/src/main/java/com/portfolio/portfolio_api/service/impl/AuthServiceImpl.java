package com.portfolio.portfolio_api.service.impl;

import com.portfolio.portfolio_api.dto.request.LoginRequest;
import com.portfolio.portfolio_api.dto.response.TokenResponse;
import com.portfolio.portfolio_api.security.JwtTokenService;
import com.portfolio.portfolio_api.service.AuthService;
import com.portfolio.portfolio_api.util.RateLimiter;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

@Service
public class AuthServiceImpl implements AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtTokenService jwtTokenService;
    private final RateLimiter loginRateLimiter;

    public AuthServiceImpl(
            AuthenticationManager authenticationManager,
            JwtTokenService jwtTokenService,
            @Qualifier("loginRateLimiter") RateLimiter loginRateLimiter) {
        this.authenticationManager = authenticationManager;
        this.jwtTokenService = jwtTokenService;
        this.loginRateLimiter = loginRateLimiter;
    }

    @Override
    public TokenResponse login(LoginRequest request, String clientKey) {
        loginRateLimiter.checkAndRecord(clientKey);

        // Throws BadCredentialsException (-> 401) for an unknown user or a wrong password alike,
        // so the response never reveals which usernames exist.
        Authentication authentication = authenticationManager.authenticate(
                UsernamePasswordAuthenticationToken.unauthenticated(request.username(), request.password()));

        return jwtTokenService.issueToken(authentication);
    }
}
