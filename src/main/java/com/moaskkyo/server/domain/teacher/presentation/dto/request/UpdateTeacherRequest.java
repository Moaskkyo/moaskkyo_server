package com.moaskkyo.server.domain.teacher.presentation.dto.request;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonSetter;
import com.moaskkyo.server.domain.teacher.domain.Teacher;
import jakarta.validation.constraints.Size;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import tools.jackson.databind.JsonNode;

@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class UpdateTeacherRequest {

    @Size(min = 1, max = Teacher.NAME_MAX_LENGTH, message = "선생님 이름은 1자 이상 {max}자 이하로 입력해 주세요.")
    private String name;
    private Long subjectId;
    private Long placeId;
    private Boolean confirmSameName;

    @JsonIgnore
    private boolean nameSpecified;
    @JsonIgnore
    private boolean subjectIdSpecified;
    @JsonIgnore
    private boolean placeIdSpecified;

    @JsonSetter("name")
    private void setName(JsonNode value) {
        nameSpecified = true;
        name = readText(value);
    }

    @JsonSetter("subjectId")
    private void setSubjectId(JsonNode value) {
        subjectIdSpecified = true;
        subjectId = readId(value, "과목 ID");
    }

    @JsonSetter("placeId")
    private void setPlaceId(JsonNode value) {
        placeIdSpecified = true;
        placeId = readId(value, "교무실 ID");
    }

    private static Long readId(JsonNode value, String label) {
        if (isNull(value)) {
            return null;
        }
        if (!value.isIntegralNumber() || !value.canConvertToLong()) {
            throw new IllegalArgumentException(label + "는 정수로 입력해 주세요.");
        }
        return value.asLong();
    }

    private static String readText(JsonNode value) {
        if (isNull(value)) {
            return null;
        }
        if (!value.isString()) {
            throw new IllegalArgumentException("문자열로 입력해 주세요.");
        }
        return value.asString().strip();
    }

    private static boolean isNull(JsonNode value) {
        return value == null || value.isNull();
    }
}
