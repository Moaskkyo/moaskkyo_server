package com.moaskkyo.server.domain.dday.presentation;

import com.moaskkyo.server.domain.dday.presentation.dto.request.CreateMyDdayRequest;
import com.moaskkyo.server.domain.dday.presentation.dto.response.CreateMyDdayResponse;
import com.moaskkyo.server.domain.dday.presentation.dto.response.GetMyDdayListResponse;
import com.moaskkyo.server.domain.dday.service.CreateMyDdayService;
import com.moaskkyo.server.domain.dday.service.DeleteMyDdayService;
import com.moaskkyo.server.domain.dday.service.GetMyDdayListService;
import com.moaskkyo.server.global.auth.JwtTokenProvider;
import com.moaskkyo.server.global.auth.Role;
import jakarta.validation.Valid;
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
@RequestMapping("/api/ddays")
@RequiredArgsConstructor
public class DdayController {

    private final CreateMyDdayService createMyDdayService;
    private final DeleteMyDdayService deleteMyDdayService;
    private final GetMyDdayListService getMyDdayListService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CreateMyDdayResponse createMyDday(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody CreateMyDdayRequest request) {
        Long userId = Long.valueOf(jwt.getSubject());
        Role role = Role.valueOf(jwt.getClaimAsString(JwtTokenProvider.CLAIM_ROLE));
        return createMyDdayService.execute(userId, role, request);
    }

    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    public GetMyDdayListResponse getMyDdayList(@AuthenticationPrincipal Jwt jwt) {
        Long userId = Long.valueOf(jwt.getSubject());
        Role role = Role.valueOf(jwt.getClaimAsString(JwtTokenProvider.CLAIM_ROLE));
        return getMyDdayListService.execute(userId, role);
    }

    @DeleteMapping("/{ddayId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteMyDday(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable Long ddayId) {
        Long userId = Long.valueOf(jwt.getSubject());
        Role role = Role.valueOf(jwt.getClaimAsString(JwtTokenProvider.CLAIM_ROLE));
        deleteMyDdayService.execute(userId, role, ddayId);
    }
}
