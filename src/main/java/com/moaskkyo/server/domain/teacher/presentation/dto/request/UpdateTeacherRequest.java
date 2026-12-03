package com.moaskkyo.server.domain.teacher.presentation.dto.request;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonSetter;
import com.moaskkyo.server.domain.place.domain.Place;
import com.moaskkyo.server.domain.teacher.domain.Teacher;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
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
    @Min(value = 1, message = "층은 1층부터 9층까지 입력해 주세요.")
    @Max(value = 9, message = "층은 1층부터 9층까지 입력해 주세요.")
    private Integer floor;

    @Size(min = 1, max = Place.NAME_MAX_LENGTH, message = "교무실 이름은 1자 이상 {max}자 이하로 입력해 주세요.")
    private String officeName;
    private Boolean confirmSameName;

    @JsonIgnore
    private boolean nameSpecified;
    @JsonIgnore
    private boolean subjectIdSpecified;
    @JsonIgnore
    private boolean floorSpecified;
    @JsonIgnore
    private boolean officeNameSpecified;

    @JsonSetter("name")
    private void setName(JsonNode value) {
        nameSpecified = true;
        name = readText(value);
    }

    @JsonSetter("subjectId")
    private void setSubjectId(JsonNode value) {
        subjectIdSpecified = true;
        if (isNull(value)) {
            subjectId = null;
            return;
        }
        if (!value.isIntegralNumber() || !value.canConvertToLong()) {
            throw new IllegalArgumentException("과목 ID는 정수로 입력해 주세요.");
        }
        subjectId = value.asLong();
    }

    @JsonSetter("floor")
    private void setFloor(JsonNode value) {
        floorSpecified = true;
        if (isNull(value)) {
            floor = null;
            return;
        }
        if (!value.isIntegralNumber() || !value.canConvertToInt()) {
            throw new IllegalArgumentException("층은 정수로 입력해 주세요.");
        }
        floor = value.asInt();
    }

    @JsonSetter("officeName")
    private void setOfficeName(JsonNode value) {
        officeNameSpecified = true;
        officeName = readText(value);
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
