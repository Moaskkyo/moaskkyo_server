package com.moaskkyo.server.domain.place.presentation.dto.response;

import com.moaskkyo.server.domain.place.domain.Place;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class PlaceResponse {

    private final Long placeId;
    private final String name;
    private final int floor;

    public static PlaceResponse from(Place place) {
        return new PlaceResponse(place.getPlaceId(), place.getName(), place.getFloor());
    }
}
