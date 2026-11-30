package com.moaskkyo.server.domain.user.service;

import com.moaskkyo.server.domain.user.domain.User;
import com.moaskkyo.server.domain.user.domain.repository.UserRepository;
import com.moaskkyo.server.domain.user.presentation.dto.request.LoginRequest;
import com.moaskkyo.server.domain.user.presentation.dto.response.LoginResponse;
import com.moaskkyo.server.global.auth.IssuedTokens;
import com.moaskkyo.server.global.auth.JwtTokenProvider;
import com.moaskkyo.server.global.auth.Role;
import com.moaskkyo.server.global.error.BusinessException;
import com.moaskkyo.server.global.error.ErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class LoginService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;

    @Transactional(readOnly = true)
    public LoginResponse execute(LoginRequest request) {
        String phoneNumber = request.getPhoneNumber().trim().replace("-", "");
        User user = userRepository.findWithSchoolByPhoneNumber(phoneNumber)
                .orElseThrow(() -> new BusinessException(ErrorCode.INVALID_CREDENTIALS));

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new BusinessException(ErrorCode.INVALID_CREDENTIALS);
        }

        IssuedTokens tokens = jwtTokenProvider.issue(user.getUserId(), Role.STUDENT);
        return LoginResponse.of(user, tokens);
    }
}
