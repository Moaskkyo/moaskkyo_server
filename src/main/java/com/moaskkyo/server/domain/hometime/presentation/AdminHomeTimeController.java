package com.moaskkyo.server.domain.hometime.presentation;

import com.moaskkyo.server.domain.hometime.presentation.dto.request.CreateHomeTimeRequest;
import com.moaskkyo.server.domain.hometime.presentation.dto.request.UpdateHomeTimeRequest;
import com.moaskkyo.server.domain.hometime.presentation.dto.response.GetHomeTimeListResponse;
import com.moaskkyo.server.domain.hometime.presentation.dto.response.HomeTimeSummaryResponse;
import com.moaskkyo.server.domain.hometime.service.CreateHomeTimeService;
import com.moaskkyo.server.domain.hometime.service.DeleteHomeTimeService;
import com.moaskkyo.server.domain.hometime.service.GetHomeTimeListService;
import com.moaskkyo.server.domain.hometime.service.UpdateHomeTimeService;
import jakarta.validation.Valid;
import java.time.LocalDate;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/home-times")
@RequiredArgsConstructor
public class AdminHomeTimeController {

    private final GetHomeTimeListService getHomeTimeListService;
    private final CreateHomeTimeService createHomeTimeService;
    private final UpdateHomeTimeService updateHomeTimeService;
    private final DeleteHomeTimeService deleteHomeTimeService;

    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    public GetHomeTimeListResponse getHomeTimeList(
            @AuthenticationPrincipal Jwt jwt,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return getHomeTimeListService.execute(Long.parseLong(jwt.getSubject()), startDate, endDate);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public HomeTimeSummaryResponse createHomeTime(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody CreateHomeTimeRequest request) {
        return createHomeTimeService.execute(Long.parseLong(jwt.getSubject()), request);
    }

    @PatchMapping("/{homeTimeId}")
    @ResponseStatus(HttpStatus.OK)
    public HomeTimeSummaryResponse updateHomeTime(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable Long homeTimeId,
            @Valid @RequestBody UpdateHomeTimeRequest request) {
        return updateHomeTimeService.execute(Long.parseLong(jwt.getSubject()), homeTimeId, request);
    }

    @DeleteMapping("/{homeTimeId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteHomeTime(@AuthenticationPrincipal Jwt jwt, @PathVariable Long homeTimeId) {
        deleteHomeTimeService.execute(Long.parseLong(jwt.getSubject()), homeTimeId);
    }
}
