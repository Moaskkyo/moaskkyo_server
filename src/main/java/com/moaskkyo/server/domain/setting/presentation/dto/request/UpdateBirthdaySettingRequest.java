package com.moaskkyo.server.domain.setting.presentation.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@Builder
public class UpdateBirthdaySettingRequest {

    @NotNull(message = "공개 여부를 확인해 주세요.")
    private Boolean birthdayPublic;
}
