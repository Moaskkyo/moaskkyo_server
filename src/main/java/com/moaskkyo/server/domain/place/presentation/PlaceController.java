package com.moaskkyo.server.domain.place.presentation;

import com.moaskkyo.server.domain.place.presentation.dto.request.CreatePlaceRequest;
import com.moaskkyo.server.domain.place.presentation.dto.response.PlaceResponse;
import com.moaskkyo.server.domain.place.presentation.dto.response.DeletePlaceResponse;
import com.moaskkyo.server.domain.place.service.CreatePlaceService;
import com.moaskkyo.server.domain.place.service.GetPlaceListService;
import com.moaskkyo.server.domain.place.service.DeletePlaceService;
import com.moaskkyo.server.domain.place.presentation.dto.request.UpdatePlaceRequest;
import com.moaskkyo.server.domain.place.service.UpdatePlaceService;
import org.springframework.web.bind.annotation.PatchMapping;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/places")
@RequiredArgsConstructor
public class PlaceController {

    private final CreatePlaceService createPlaceService;
    private final DeletePlaceService deletePlaceService;

    private final UpdatePlaceService updatePlaceService;
    private final GetPlaceListService getPlaceListService;

    @GetMapping
    public List<PlaceResponse> getPlaces(@AuthenticationPrincipal Jwt jwt) {
        return getPlaceListService.execute(Long.valueOf(jwt.getSubject()));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PlaceResponse createPlace(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody CreatePlaceRequest request) {
        return createPlaceService.execute(Long.valueOf(jwt.getSubject()), request);
    }

    @PatchMapping("/{placeId}")
    public PlaceResponse updatePlace(@AuthenticationPrincipal Jwt jwt, @PathVariable Long placeId,
            @Valid @RequestBody UpdatePlaceRequest request) {
        return updatePlaceService.execute(Long.valueOf(jwt.getSubject()), placeId, request);
    }

    @DeleteMapping("/{placeId}")
    public DeletePlaceResponse deletePlace(@AuthenticationPrincipal Jwt jwt, @PathVariable Long placeId) {
        deletePlaceService.execute(Long.valueOf(jwt.getSubject()), placeId);
        return new DeletePlaceResponse(placeId);
    }
}
