package com.moaskkyo.server.domain.assessment.presentation.dto.response;

import java.util.List;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@Getter
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@Builder
public class GetAssessmentListResponse {

    private final int schoolYear;
    private final List<AssessmentSummaryResponse> items;
}
