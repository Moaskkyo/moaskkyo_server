package com.moaskkyo.server.domain.calendar.presentation;

import com.moaskkyo.server.domain.calendar.presentation.dto.request.CreateAcademicScheduleRequest;
import com.moaskkyo.server.domain.calendar.presentation.dto.request.UpdateAcademicScheduleRequest;
import com.moaskkyo.server.domain.calendar.presentation.dto.response.AdminAcademicScheduleListResponse;
import com.moaskkyo.server.domain.calendar.presentation.dto.response.CreateAcademicScheduleResponse;
import com.moaskkyo.server.domain.calendar.service.CreateAcademicScheduleService;
import com.moaskkyo.server.domain.calendar.service.DeleteAcademicScheduleService;
import com.moaskkyo.server.domain.calendar.service.GetAdminAcademicScheduleListService;
import com.moaskkyo.server.domain.calendar.service.UpdateAcademicScheduleService;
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
@RequestMapping("/api/admin/academics")
@RequiredArgsConstructor
public class AdminAcademicScheduleController {

    private final GetAdminAcademicScheduleListService service;
    private final CreateAcademicScheduleService createAcademicScheduleService;
    private final UpdateAcademicScheduleService updateAcademicScheduleService;
    private final DeleteAcademicScheduleService deleteAcademicScheduleService;

    @GetMapping
    public AdminAcademicScheduleListResponse getSchedules(
            @AuthenticationPrincipal Jwt jwt,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return service.execute(Long.parseLong(jwt.getSubject()), startDate, endDate);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CreateAcademicScheduleResponse createSchedule(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody CreateAcademicScheduleRequest request) {
        return createAcademicScheduleService.execute(Long.parseLong(jwt.getSubject()), request);
    }

    @PatchMapping("/{academicId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void updateSchedule(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable Long academicId,
            @Valid @RequestBody UpdateAcademicScheduleRequest request) {
        updateAcademicScheduleService.execute(Long.parseLong(jwt.getSubject()), academicId, request);
    }

    @DeleteMapping("/{academicId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteSchedule(@AuthenticationPrincipal Jwt jwt, @PathVariable Long academicId) {
        deleteAcademicScheduleService.execute(Long.parseLong(jwt.getSubject()), academicId);
    }
}
