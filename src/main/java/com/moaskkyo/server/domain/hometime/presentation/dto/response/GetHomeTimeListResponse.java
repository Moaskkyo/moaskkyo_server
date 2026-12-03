package com.moaskkyo.server.domain.hometime.presentation.dto.response;

import java.util.List;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@Getter
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@Builder
public class GetHomeTimeListResponse {

    private final List<HomeTimeSummaryResponse> items;
}
