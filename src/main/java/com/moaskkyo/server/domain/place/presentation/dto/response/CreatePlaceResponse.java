package com.moaskkyo.server.domain.place.presentation.dto.response;

import com.moaskkyo.server.domain.place.domain.Place;
import com.moaskkyo.server.domain.place.domain.PlaceType;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class CreatePlaceResponse {

    private final Long placeId;
    private final String name;
    private final int floor;
    private final PlaceType type;

    public static CreatePlaceResponse from(Place place) {
        return new CreatePlaceResponse(place.getPlaceId(), place.getName(), place.getFloor(), place.getType());
    }
}
