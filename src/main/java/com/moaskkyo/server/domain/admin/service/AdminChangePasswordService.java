package com.moaskkyo.server.domain.admin.service;

import com.moaskkyo.server.domain.admin.domain.Admin;
import com.moaskkyo.server.domain.admin.domain.repository.AdminRepository;
import com.moaskkyo.server.domain.admin.presentation.dto.request.AdminChangePasswordRequest;
import com.moaskkyo.server.domain.admin.presentation.dto.response.AdminChangePasswordResponse;
import com.moaskkyo.server.global.error.BusinessException;
import com.moaskkyo.server.global.error.ErrorCode;
import java.nio.charset.StandardCharsets;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AdminChangePasswordService {

    private static final int BCRYPT_MAX_PASSWORD_BYTES = 72;

    private final AdminRepository adminRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public AdminChangePasswordResponse execute(Long adminId, AdminChangePasswordRequest request) {
        String newPassword = request.getNewPassword();
        if (newPassword.getBytes(StandardCharsets.UTF_8).length > BCRYPT_MAX_PASSWORD_BYTES) {
            throw new BusinessException(ErrorCode.VALIDATION_FAILED, "새 비밀번호는 72바이트 이하로 입력해 주세요.");
        }

        Admin admin = adminRepository.findByIdForUpdate(adminId)
                .orElseThrow(() -> new BusinessException(ErrorCode.ADMIN_NOT_FOUND));
        if (!passwordEncoder.matches(request.getCurrentPassword(), admin.getPassword())) {
            throw new BusinessException(ErrorCode.INVALID_CURRENT_PASSWORD);
        }

        admin.changePassword(passwordEncoder.encode(newPassword));
        return new AdminChangePasswordResponse("비밀번호를 변경했습니다.");
    }
}
