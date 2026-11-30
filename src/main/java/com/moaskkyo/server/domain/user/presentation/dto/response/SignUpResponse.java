package com.moaskkyo.server.domain.user.presentation.dto.response;

import com.moaskkyo.server.domain.user.domain.User;
import com.moaskkyo.server.global.auth.IssuedTokens;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@Getter
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@Builder
public class SignUpResponse {

    private final String accessToken;
    private final String tokenType;
    private final long expiresInSeconds;
    private final String refreshToken;
    private final long refreshExpiresInSeconds;
    private final Long userId;
    private final String name;
    private final String schoolName;
    private final String atptCode;
    private final String schoolCode;
    private final int grade;
    private final int classNumber;
    private final int studentNumber;

    public static SignUpResponse of(User user, IssuedTokens tokens) {
        return SignUpResponse.builder()
                .accessToken(tokens.accessToken())
                .tokenType(IssuedTokens.TOKEN_TYPE)
                .expiresInSeconds(tokens.expiresInSeconds())
                .refreshToken(tokens.refreshToken())
                .refreshExpiresInSeconds(tokens.refreshExpiresInSeconds())
                .userId(user.getUserId())
                .name(user.getName())
                .schoolName(user.getSchool().getName())
                .atptCode(user.getSchool().getAtptCode())
                .schoolCode(user.getSchool().getSchoolCode())
                .grade(user.getGrade())
                .classNumber(user.getClassNumber())
                .studentNumber(user.getStudentNumber())
                .build();
    }
}
