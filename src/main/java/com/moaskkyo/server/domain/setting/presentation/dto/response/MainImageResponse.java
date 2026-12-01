package com.moaskkyo.server.domain.setting.presentation.dto.response;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@Getter
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@Builder
public class MainImageResponse {

    private final String imageUrl;
    private final Boolean isDefault;
}
