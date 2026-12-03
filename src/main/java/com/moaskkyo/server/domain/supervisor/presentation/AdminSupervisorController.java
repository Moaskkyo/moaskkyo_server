package com.moaskkyo.server.domain.supervisor.presentation;

import com.moaskkyo.server.domain.supervisor.presentation.dto.request.AssignSupervisorRequest;
import com.moaskkyo.server.domain.supervisor.presentation.dto.response.AdminSupervisorSummaryResponse;
import com.moaskkyo.server.domain.supervisor.presentation.dto.response.GetAdminSupervisorListResponse;
import com.moaskkyo.server.domain.supervisor.service.AssignSupervisorService;
import com.moaskkyo.server.domain.supervisor.service.GetAdminSupervisorListService;
import jakarta.validation.Valid;
import java.time.LocalDate;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/supervisors")
@RequiredArgsConstructor
public class AdminSupervisorController {

    private final GetAdminSupervisorListService getAdminSupervisorListService;
    private final AssignSupervisorService assignSupervisorService;

    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    public GetAdminSupervisorListResponse getSupervisorList(
            @AuthenticationPrincipal Jwt jwt,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return getAdminSupervisorListService.execute(Long.parseLong(jwt.getSubject()), date);
    }

    @PutMapping
    @ResponseStatus(HttpStatus.OK)
    public AdminSupervisorSummaryResponse assignSupervisor(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody AssignSupervisorRequest request) {
        return assignSupervisorService.execute(Long.parseLong(jwt.getSubject()), request);
    }
}
