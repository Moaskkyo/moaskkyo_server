package com.moaskkyo.server.domain.teacher.presentation.dto.request;

import com.fasterxml.jackson.annotation.JsonSetter;
import com.moaskkyo.server.domain.teacher.domain.Teacher;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import tools.jackson.databind.JsonNode;

@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class CreateTeacherRequest {

    @NotBlank(message = "선생님 이름을 입력해 주세요.")
    @Size(max = Teacher.NAME_MAX_LENGTH, message = "선생님 이름은 {max}자 이하로 입력해 주세요.")
    private String name;
    private Long subjectId;
    private Long placeId;
    private Boolean confirmSameName;

    // Jackson의 숫자→문자열, 소수→정수 변환을 이 요청에서 막는다.
    @JsonSetter("name")
    private void setName(JsonNode value) {
        this.name = readText(value, "선생님 이름");
    }

    @JsonSetter("subjectId")
    private void setSubjectId(JsonNode value) {
        this.subjectId = readId(value, "과목 ID");
    }

    @JsonSetter("placeId")
    private void setPlaceId(JsonNode value) {
        this.placeId = readId(value, "교무실 ID");
    }

    private static Long readId(JsonNode value, String label) {
        if (!isPresent(value)) {
            return null;
        }
        if (!value.isIntegralNumber() || !value.canConvertToLong()) {
            throw new IllegalArgumentException(label + "는 정수로 입력해 주세요.");
        }
        return value.asLong();
    }

    private static String readText(JsonNode value, String label) {
        if (!isPresent(value)) {
            return null;
        }
        if (!value.isString()) {
            throw new IllegalArgumentException(label + "은 문자열로 입력해 주세요.");
        }
        return value.asString().strip();
    }

    private static boolean isPresent(JsonNode value) {
        return value != null && !value.isNull();
    }
}
