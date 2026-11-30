package com.moaskkyo.server.domain.teacher.presentation.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class GetTeacherListResponse {

    private final List<Item> items;

    @Getter
    @AllArgsConstructor
    @JsonInclude(JsonInclude.Include.ALWAYS)
    public static class Item {

        private final Long teacherId;
        private final String name;
        private final String displayName;
        private final Long subjectId;
        private final String subjectName;
        private final Long placeId;
        private final Integer floor;
        private final String officeName;
    }
}
