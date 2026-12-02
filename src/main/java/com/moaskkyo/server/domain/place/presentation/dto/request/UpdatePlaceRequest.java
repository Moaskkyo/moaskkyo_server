package com.moaskkyo.server.domain.place.presentation.dto.request;

import com.moaskkyo.server.domain.place.domain.Place;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonSetter;
import com.fasterxml.jackson.annotation.Nulls;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Size;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@AllArgsConstructor
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class UpdatePlaceRequest {

    @JsonSetter(nulls = Nulls.FAIL)
    private String name;

    @JsonSetter(nulls = Nulls.FAIL)
    @Min(value = 1, message = "층은 1층부터 9층까지 입력해 주세요.")
    @Max(value = 9, message = "층은 1층부터 9층까지 입력해 주세요.")
    private Integer floor;

    @Size(min = 1, max = Place.NAME_MAX_LENGTH, message = "장소명은 1자 이상 {max}자 이하로 입력해 주세요.")
    public String getName() {
        return name == null ? null : name.strip();
    }

    @JsonIgnore
    @AssertTrue(message = "장소명이나 층을 입력해 주세요.")
    public boolean isChangeRequested() {
        return name != null || floor != null;
    }
}
