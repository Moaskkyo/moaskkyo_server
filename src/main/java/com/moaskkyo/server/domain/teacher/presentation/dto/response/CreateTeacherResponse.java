package com.moaskkyo.server.domain.teacher.presentation.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@JsonInclude(JsonInclude.Include.ALWAYS)
public class CreateTeacherResponse {

    private final Long teacherId;
    private final String name;
    private final String displayName;
    private final Long subjectId;
    private final Long placeId;
    private final Integer floor;
    private final String officeName;
}
