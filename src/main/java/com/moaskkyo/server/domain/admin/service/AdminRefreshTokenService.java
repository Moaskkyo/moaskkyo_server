package com.moaskkyo.server.domain.admin.service;

import com.moaskkyo.server.domain.admin.presentation.dto.request.AdminRefreshTokenRequest;
import com.moaskkyo.server.domain.admin.presentation.dto.response.AdminRefreshTokenResponse;
import com.moaskkyo.server.global.auth.JwtTokenProvider;
import com.moaskkyo.server.global.auth.Role;
import com.moaskkyo.server.global.error.BusinessException;
import com.moaskkyo.server.global.error.ErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AdminRefreshTokenService {

    private final JwtTokenProvider jwtTokenProvider;

    public AdminRefreshTokenResponse execute(AdminRefreshTokenRequest request) {
        JwtTokenProvider.RefreshTokenClaims claims = jwtTokenProvider.parseRefreshToken(request.getRefreshToken());

        if (claims.role() != Role.ADMIN) {
            throw new BusinessException(ErrorCode.INVALID_REFRESH_TOKEN);
        }
        return AdminRefreshTokenResponse.from(jwtTokenProvider.issue(claims.userId(), Role.ADMIN));
    }
}
