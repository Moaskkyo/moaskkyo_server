package com.moaskkyo.server.domain.setting.service;

import com.moaskkyo.server.domain.user.domain.UserSetting;
import com.moaskkyo.server.domain.setting.domain.repository.UserSettingRepository;
import com.moaskkyo.server.domain.setting.presentation.dto.request.UpdateBirthdaySettingRequest;
import com.moaskkyo.server.domain.setting.presentation.dto.response.BirthdaySettingResponse;
import com.moaskkyo.server.global.auth.Role;
import com.moaskkyo.server.global.error.BusinessException;
import com.moaskkyo.server.global.error.ErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UpdateBirthdaySettingService {

    private final UserSettingRepository userSettingRepository;

    @Transactional
    public BirthdaySettingResponse execute(Long userId, Role role, UpdateBirthdaySettingRequest request) {
        if (role != Role.STUDENT) {
            throw new BusinessException(ErrorCode.FORBIDDEN_ROLE);
        }
        UserSetting setting = userSettingRepository.findByUserUserId(userId)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));
        setting.changeBirthdayPublic(request.getBirthdayPublic());
        return BirthdaySettingResponse.builder()
                .birthdayPublic(setting.isBirthdayPublic())
                .build();
    }
}
