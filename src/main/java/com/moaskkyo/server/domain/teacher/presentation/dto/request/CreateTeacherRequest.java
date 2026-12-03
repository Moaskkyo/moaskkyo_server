package com.moaskkyo.server.domain.teacher.presentation.dto.request;

import com.fasterxml.jackson.annotation.JsonSetter;
import com.moaskkyo.server.domain.place.domain.Place;
import com.moaskkyo.server.domain.teacher.domain.Teacher;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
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
    @Min(value = 1, message = "층은 1층부터 9층까지 입력해 주세요.")
    @Max(value = 9, message = "층은 1층부터 9층까지 입력해 주세요.")
    private Integer floor;

    @Size(min = 1, max = Place.NAME_MAX_LENGTH, message = "교무실 이름은 1자 이상 {max}자 이하로 입력해 주세요.")
    private String officeName;

    private Boolean confirmSameName;

    // Jackson의 숫자→문자열, 소수→정수 변환을 이 요청에서 막는다.
    @JsonSetter("name")
    private void setName(JsonNode value) {
        this.name = readText(value, "선생님 이름");
    }

    @JsonSetter("officeName")
    private void setOfficeName(JsonNode value) {
        this.officeName = readText(value, "교무실 이름");
    }

    @JsonSetter("subjectId")
    private void setSubjectId(JsonNode value) {
        if (!isPresent(value)) {
            this.subjectId = null;
            return;
        }
        if (!value.isIntegralNumber() || !value.canConvertToLong()) {
            throw new IllegalArgumentException("과목 ID는 정수로 입력해 주세요.");
        }
        this.subjectId = value.asLong();
    }

    @JsonSetter("floor")
    private void setFloor(JsonNode value) {
        if (!isPresent(value)) {
            this.floor = null;
            return;
        }
        if (!value.isIntegralNumber() || !value.canConvertToInt()) {
            throw new IllegalArgumentException("층은 정수로 입력해 주세요.");
        }
        this.floor = value.asInt();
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
