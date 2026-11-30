package com.moaskkyo.server.domain.user.presentation;

import com.moaskkyo.server.domain.user.presentation.dto.request.LoginRequest;
import com.moaskkyo.server.domain.user.presentation.dto.request.RefreshTokenRequest;
import com.moaskkyo.server.domain.user.presentation.dto.request.SignUpRequest;
import com.moaskkyo.server.domain.user.presentation.dto.request.VerifyInviteCodeRequest;
import com.moaskkyo.server.domain.user.presentation.dto.response.BirthdayResponse;
import com.moaskkyo.server.domain.user.presentation.dto.response.LoginResponse;
import com.moaskkyo.server.domain.user.presentation.dto.response.RefreshTokenResponse;
import com.moaskkyo.server.domain.user.presentation.dto.response.SignUpResponse;
import com.moaskkyo.server.domain.user.presentation.dto.response.VerifyInviteCodeResponse;
import com.moaskkyo.server.domain.user.service.GetBirthdayService;
import com.moaskkyo.server.domain.user.service.LoginService;
import com.moaskkyo.server.domain.user.service.RefreshTokenService;
import com.moaskkyo.server.domain.user.service.SignUpService;
import com.moaskkyo.server.domain.user.service.VerifyInviteCodeService;
import com.moaskkyo.server.global.error.BusinessException;
import com.moaskkyo.server.global.error.ErrorCode;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
public class UserController {

    private final VerifyInviteCodeService verifyInviteCodeService;
    private final SignUpService signUpService;
    private final LoginService loginService;
    private final RefreshTokenService refreshTokenService;
    private final GetBirthdayService getBirthdayService;

    @PostMapping("/invite/verify")
    public ResponseEntity<VerifyInviteCodeResponse> verifyInviteCode(@RequestBody VerifyInviteCodeRequest request) {
        return ResponseEntity.ok(verifyInviteCodeService.execute(request));
    }

    @PostMapping("/signup")
    public ResponseEntity<SignUpResponse> signUp(@Valid @RequestBody SignUpRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(signUpService.execute(request));
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(loginService.execute(request));
    }

    @PostMapping("/refresh")
    public ResponseEntity<RefreshTokenResponse> refresh(@RequestBody RefreshTokenRequest request) {
        return ResponseEntity.ok(refreshTokenService.execute(request));
    }

    @GetMapping("/birthday")
    public ResponseEntity<BirthdayResponse> getBirthday(@AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(getBirthdayService.execute(resolveUserId(jwt)));
    }

    private Long resolveUserId(Jwt jwt) {
        try {
            return Long.valueOf(jwt.getSubject());
        } catch (NumberFormatException | NullPointerException e) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED);
        }
    }
}
