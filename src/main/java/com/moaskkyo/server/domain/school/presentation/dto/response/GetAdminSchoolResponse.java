package com.moaskkyo.server.domain.school.presentation.dto.response;

import com.moaskkyo.server.domain.school.domain.School;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@Getter
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@Builder
public class GetAdminSchoolResponse {

    private final String schoolName;
    // 학생 회원가입에 쓰는 학교 초대 코드
    private final String inviteCode;

    public static GetAdminSchoolResponse from(School school) {
        return GetAdminSchoolResponse.builder()
                .schoolName(school.getName())
                .inviteCode(school.getJoinCode())
                .build();
    }
}
