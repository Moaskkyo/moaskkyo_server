package com.moaskkyo.server.domain.place.presentation;

import com.moaskkyo.server.domain.place.presentation.dto.request.CreatePlaceRequest;
import com.moaskkyo.server.domain.place.presentation.dto.response.CreatePlaceResponse;
import com.moaskkyo.server.domain.place.service.CreatePlaceService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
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

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CreatePlaceResponse createPlace(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody CreatePlaceRequest request) {
        return createPlaceService.execute(Long.valueOf(jwt.getSubject()), request);
    }
}
