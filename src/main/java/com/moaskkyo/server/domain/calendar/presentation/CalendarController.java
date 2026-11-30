package com.moaskkyo.server.domain.calendar.presentation;

import com.moaskkyo.server.domain.calendar.presentation.dto.response.GetAcademicScheduleListResponse;
import com.moaskkyo.server.domain.calendar.presentation.dto.response.GetAssessmentScheduleListResponse;
import com.moaskkyo.server.domain.calendar.service.GetAcademicScheduleListService;
import com.moaskkyo.server.domain.calendar.presentation.dto.response.GetBirthdayListResponse;
import com.moaskkyo.server.domain.calendar.service.GetAssessmentScheduleListService;
import com.moaskkyo.server.domain.calendar.service.GetBirthdayListService;
import com.moaskkyo.server.domain.calendar.presentation.dto.request.UpdateCalendarSettingRequest;
import com.moaskkyo.server.domain.calendar.presentation.dto.response.UpdateCalendarSettingResponse;
import com.moaskkyo.server.domain.calendar.service.UpdateCalendarSettingService;
import com.moaskkyo.server.domain.calendar.presentation.dto.request.CreateCalendarDetailRequest;
import com.moaskkyo.server.domain.calendar.service.CreateCalendarDetailService;
import com.moaskkyo.server.domain.calendar.presentation.dto.response.GetCalendarDetailResponse;
import com.moaskkyo.server.domain.calendar.service.GetCalendarDetailService;
import com.moaskkyo.server.domain.calendar.presentation.dto.request.UpdateCalendarDetailRequest;
import com.moaskkyo.server.domain.calendar.service.UpdateCalendarDetailService;
import com.moaskkyo.server.domain.calendar.service.DeleteCalendarDetailService;
import com.moaskkyo.server.global.auth.JwtTokenProvider;
import com.moaskkyo.server.global.auth.Role;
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
@RequestMapping("/api/calendar")
@RequiredArgsConstructor
public class CalendarController {

    private final GetAcademicScheduleListService getAcademicScheduleListService;
    private final GetAssessmentScheduleListService getAssessmentScheduleListService;
    private final GetBirthdayListService getBirthdayListService;
    private final UpdateCalendarSettingService updateCalendarSettingService;
    private final GetCalendarDetailService getCalendarDetailService;
    private final CreateCalendarDetailService createCalendarDetailService;
    private final UpdateCalendarDetailService updateCalendarDetailService;
    private final DeleteCalendarDetailService deleteCalendarDetailService;

    @GetMapping("/academics")
    @ResponseStatus(HttpStatus.OK)
    public GetAcademicScheduleListResponse getAcademicScheduleList(
            @AuthenticationPrincipal Jwt jwt,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        Long userId = Long.valueOf(jwt.getSubject());
        Role role = Role.valueOf(jwt.getClaimAsString(JwtTokenProvider.CLAIM_ROLE));
        return getAcademicScheduleListService.execute(userId, role, startDate, endDate);
    }

    @GetMapping("/assessments")
    @ResponseStatus(HttpStatus.OK)
    public GetAssessmentScheduleListResponse getAssessmentScheduleList(
            @AuthenticationPrincipal Jwt jwt,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        Long userId = Long.valueOf(jwt.getSubject());
        Role role = Role.valueOf(jwt.getClaimAsString(JwtTokenProvider.CLAIM_ROLE));
        return getAssessmentScheduleListService.execute(userId, role, startDate, endDate);
    }

    @GetMapping("/birthdays")
    @ResponseStatus(HttpStatus.OK)
    public GetBirthdayListResponse getBirthdayList(
            @AuthenticationPrincipal Jwt jwt,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        Long userId = Long.valueOf(jwt.getSubject());
        Role role = Role.valueOf(jwt.getClaimAsString(JwtTokenProvider.CLAIM_ROLE));
        return getBirthdayListService.execute(userId, role, startDate, endDate);
    }

    @PatchMapping("/settings")
    @ResponseStatus(HttpStatus.OK)
    public UpdateCalendarSettingResponse updateCalendarSetting(
            @AuthenticationPrincipal Jwt jwt,
            @RequestBody UpdateCalendarSettingRequest request) {
        Long userId = Long.valueOf(jwt.getSubject());
        Role role = Role.valueOf(jwt.getClaimAsString(JwtTokenProvider.CLAIM_ROLE));
        return updateCalendarSettingService.execute(userId, role, request);
    }

    @GetMapping("/details")
    @ResponseStatus(HttpStatus.OK)
    public GetCalendarDetailResponse getCalendarDetail(
            @AuthenticationPrincipal Jwt jwt,
            @RequestParam(required = false) Long assessmentId,
            @RequestParam(required = false) Long academicId,
            @RequestParam(required = false) String neisKey) {
        Long userId = Long.valueOf(jwt.getSubject());
        Role role = Role.valueOf(jwt.getClaimAsString(JwtTokenProvider.CLAIM_ROLE));
        return getCalendarDetailService.execute(userId, role, assessmentId, academicId, neisKey);
    }

    @PostMapping("/details")
    @ResponseStatus(HttpStatus.CREATED)
    public void createCalendarDetail(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody CreateCalendarDetailRequest request) {
        Long userId = Long.valueOf(jwt.getSubject());
        Role role = Role.valueOf(jwt.getClaimAsString(JwtTokenProvider.CLAIM_ROLE));
        createCalendarDetailService.execute(userId, role, request);
    }

    @PatchMapping("/details/{calendarDetailId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void updateCalendarDetail(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable Long calendarDetailId,
            @Valid @RequestBody UpdateCalendarDetailRequest request) {
        Long userId = Long.valueOf(jwt.getSubject());
        Role role = Role.valueOf(jwt.getClaimAsString(JwtTokenProvider.CLAIM_ROLE));
        updateCalendarDetailService.execute(userId, role, calendarDetailId, request);
    }

    @DeleteMapping("/details/{calendarDetailId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteCalendarDetail(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable Long calendarDetailId) {
        Long userId = Long.valueOf(jwt.getSubject());
        Role role = Role.valueOf(jwt.getClaimAsString(JwtTokenProvider.CLAIM_ROLE));
        deleteCalendarDetailService.execute(userId, role, calendarDetailId);
    }
}
