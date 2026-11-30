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
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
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
    @ResponseStatus(HttpStatus.OK)
    public VerifyInviteCodeResponse verifyInviteCode(@RequestBody VerifyInviteCodeRequest request) {
        return verifyInviteCodeService.execute(request);
    }

    @PostMapping("/signup")
    @ResponseStatus(HttpStatus.CREATED)
    public SignUpResponse signUp(@Valid @RequestBody SignUpRequest request) {
        return signUpService.execute(request);
    }

    @PostMapping("/login")
    @ResponseStatus(HttpStatus.OK)
    public LoginResponse login(@Valid @RequestBody LoginRequest request) {
        return loginService.execute(request);
    }

    @PostMapping("/refresh")
    @ResponseStatus(HttpStatus.OK)
    public RefreshTokenResponse refresh(@RequestBody RefreshTokenRequest request) {
        return refreshTokenService.execute(request);
    }

    @GetMapping("/birthday")
    @ResponseStatus(HttpStatus.OK)
    public BirthdayResponse getBirthday(@AuthenticationPrincipal Jwt jwt) {
        return getBirthdayService.execute(resolveUserId(jwt));
    }

    private Long resolveUserId(Jwt jwt) {
        try {
            return Long.valueOf(jwt.getSubject());
        } catch (NumberFormatException | NullPointerException e) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED);
        }
    }
}
