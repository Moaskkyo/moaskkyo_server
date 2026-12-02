package com.moaskkyo.server.domain.subject.presentation.dto.response;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class GetSubjectListResponse {

    private final List<Item> items;

    @Getter
    @AllArgsConstructor
    public static class Item {

        private final Long subjectId;
        private final String name;
    }
}
