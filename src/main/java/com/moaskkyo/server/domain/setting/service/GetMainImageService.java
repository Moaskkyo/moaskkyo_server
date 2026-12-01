package com.moaskkyo.server.domain.setting.service;

import com.moaskkyo.server.domain.user.domain.UserSetting;
import com.moaskkyo.server.domain.setting.domain.repository.UserSettingRepository;
import com.moaskkyo.server.domain.setting.presentation.dto.response.MainImageResponse;
import com.moaskkyo.server.global.auth.Role;
import com.moaskkyo.server.global.error.BusinessException;
import com.moaskkyo.server.global.error.ErrorCode;
import com.moaskkyo.server.global.storage.MainImageStorage;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class GetMainImageService {

    private final UserSettingRepository userSettingRepository;
    private final MainImageStorage mainImageStorage;

    @Transactional(readOnly = true)
    public MainImageResponse execute(Long userId, Role role) {
        if (role != Role.STUDENT) {
            throw new BusinessException(ErrorCode.FORBIDDEN_ROLE);
        }
        UserSetting setting = userSettingRepository.findByUserUserId(userId)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));
        String fileName = setting.getMainImage();
        if (fileName == null || !mainImageStorage.exists(fileName)) {
            return MainImageResponse.builder()
                    .imageUrl(MainImageStorage.DEFAULT_IMAGE_URL)
                    .isDefault(true)
                    .build();
        }
        return MainImageResponse.builder()
                .imageUrl(mainImageStorage.urlOf(fileName))
                .isDefault(false)
                .build();
    }
}
