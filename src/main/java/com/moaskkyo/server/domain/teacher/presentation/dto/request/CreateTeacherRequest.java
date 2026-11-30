package com.moaskkyo.server.domain.teacher.presentation.dto.request;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.moaskkyo.server.domain.place.domain.Place;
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
    private Integer floor;

    @Size(min = 1, max = Place.NAME_MAX_LENGTH, message = "교무실 이름은 1자 이상 {max}자 이하로 입력해 주세요.")
    private String officeName;

    private Boolean confirmSameName;

    @JsonCreator
    private CreateTeacherRequest(
            @JsonProperty("name") JsonNode name,
            @JsonProperty("subjectId") JsonNode subjectId,
            @JsonProperty("floor") JsonNode floor,
            @JsonProperty("officeName") JsonNode officeName,
            @JsonProperty("confirmSameName") JsonNode confirmSameName) {
        if ((isPresent(name) && !name.isString())
                || (isPresent(subjectId) && !(subjectId.isIntegralNumber() && subjectId.canConvertToLong()))
                || (isPresent(floor) && !(floor.isIntegralNumber() && floor.canConvertToInt()))
                || (isPresent(officeName) && !officeName.isString())
                || (isPresent(confirmSameName) && !confirmSameName.isBoolean())) {
            throw new IllegalArgumentException("선생님 등록 요청의 입력 형식을 확인해 주세요.");
        }
        this.name = isPresent(name) ? name.asString().strip() : null;
        this.subjectId = isPresent(subjectId) ? subjectId.asLong() : null;
        this.floor = isPresent(floor) ? floor.asInt() : null;
        this.officeName = isPresent(officeName) ? officeName.asString().strip() : null;
        this.confirmSameName = isPresent(confirmSameName) ? confirmSameName.asBoolean() : null;
    }

    private static boolean isPresent(JsonNode value) {
        return value != null && !value.isNull();
    }
}
