package com.moaskkyo.server.domain.admin.presentation.dto.response;

import com.moaskkyo.server.global.auth.IssuedTokens;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@Getter
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@Builder
public class AdminRefreshTokenResponse {

    private final String accessToken;
    private final String tokenType;
    private final long expiresInSeconds;
    private final String refreshToken;
    private final long refreshExpiresInSeconds;

    public static AdminRefreshTokenResponse from(IssuedTokens tokens) {
        return AdminRefreshTokenResponse.builder()
                .accessToken(tokens.accessToken())
                .tokenType(IssuedTokens.TOKEN_TYPE)
                .expiresInSeconds(tokens.expiresInSeconds())
                .refreshToken(tokens.refreshToken())
                .refreshExpiresInSeconds(tokens.refreshExpiresInSeconds())
                .build();
    }
}
