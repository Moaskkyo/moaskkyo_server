package com.moaskkyo.server.domain.place.presentation.dto.request;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.moaskkyo.server.domain.place.domain.Place;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import tools.jackson.databind.JsonNode;

@Getter
public class CreatePlaceRequest {

    @NotBlank(message = "장소명을 입력해 주세요.")
    @Size(max = Place.NAME_MAX_LENGTH, message = "장소명은 {max}자 이하로 입력해 주세요.")
    private final String name;

    @NotNull(message = "층을 입력해 주세요.")
    @Min(value = 1, message = "층은 1층부터 9층까지 입력해 주세요.")
    @Max(value = 9, message = "층은 1층부터 9층까지 입력해 주세요.")
    private final Integer floor;

    @JsonCreator
    private CreatePlaceRequest(@JsonProperty("name") JsonNode name, @JsonProperty("floor") JsonNode floor) {
        if (name != null && !name.isNull() && !name.isString()) {
            throw new IllegalArgumentException("장소명은 문자열로 입력해 주세요.");
        }
        if (floor != null && !floor.isNull() && !(floor.isIntegralNumber() && floor.canConvertToInt())) {
            throw new IllegalArgumentException("층은 정수로 입력해 주세요.");
        }
        this.name = name == null || name.isNull() ? null : name.asString().strip();
        this.floor = floor == null || floor.isNull() ? null : floor.asInt();
    }
}
