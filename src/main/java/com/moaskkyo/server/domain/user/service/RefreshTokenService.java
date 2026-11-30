package com.moaskkyo.server.domain.user.service;

import com.moaskkyo.server.domain.user.presentation.dto.request.RefreshTokenRequest;
import com.moaskkyo.server.domain.user.presentation.dto.response.RefreshTokenResponse;
import com.moaskkyo.server.global.auth.JwtTokenProvider;
import com.moaskkyo.server.global.auth.Role;
import com.moaskkyo.server.global.error.BusinessException;
import com.moaskkyo.server.global.error.ErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
@RequiredArgsConstructor
public class RefreshTokenService {

    private final JwtTokenProvider jwtTokenProvider;

    public RefreshTokenResponse execute(RefreshTokenRequest request) {
        if (!StringUtils.hasText(request.getRefreshToken())) {
            throw new BusinessException(ErrorCode.VALIDATION_FAILED, "토큰을 확인해 주세요.");
        }

        JwtTokenProvider.RefreshTokenClaims claims = jwtTokenProvider.parseRefreshToken(request.getRefreshToken());

        if (claims.role() != Role.STUDENT) {
            throw new BusinessException(ErrorCode.INVALID_REFRESH_TOKEN);
        }
        return RefreshTokenResponse.from(jwtTokenProvider.issue(claims.userId(), Role.STUDENT));
    }
}
