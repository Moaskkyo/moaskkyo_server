package com.moaskkyo.server.domain.place.presentation.dto.request;

import com.moaskkyo.server.domain.place.domain.Place;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@AllArgsConstructor
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class CreatePlaceRequest {

    private String name;

    @NotNull(message = "층을 입력해 주세요.")
    @Min(value = 1, message = "층은 1층부터 9층까지 입력해 주세요.")
    @Max(value = 9, message = "층은 1층부터 9층까지 입력해 주세요.")
    private Integer floor;

    @NotBlank(message = "장소명을 입력해 주세요.")
    @Size(max = Place.NAME_MAX_LENGTH, message = "장소명은 {max}자 이하로 입력해 주세요.")
    public String getName() {
        return name == null ? null : name.strip();
    }
}
