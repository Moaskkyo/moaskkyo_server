package com.moaskkyo.server.domain.setting.service;

import com.moaskkyo.server.domain.user.domain.UserSetting;
import com.moaskkyo.server.domain.setting.domain.repository.UserSettingRepository;
import com.moaskkyo.server.domain.setting.presentation.dto.response.MainImageResponse;
import com.moaskkyo.server.global.auth.Role;
import com.moaskkyo.server.global.error.BusinessException;
import com.moaskkyo.server.global.error.ErrorCode;
import com.moaskkyo.server.global.storage.MainImageStorage;
import java.nio.file.Path;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Service
@RequiredArgsConstructor
public class UpdateMainImageService {

    private final UserSettingRepository userSettingRepository;
    private final MainImageStorage mainImageStorage;

    @Transactional
    public MainImageResponse execute(Long userId, Role role, MultipartFile image) {
        if (role != Role.STUDENT) {
            throw new BusinessException(ErrorCode.FORBIDDEN_ROLE);
        }
        UserSetting setting = userSettingRepository.findByUserUserId(userId)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));
        Path temp = mainImageStorage.writeTemp(image);
        String fileName = userId + "." + mainImageStorage.extensionOf(temp);
        setting.changeMainImage(fileName);
        mainImageStorage.replace(temp, fileName);
        return MainImageResponse.builder()
                .imageUrl(mainImageStorage.urlOf(fileName))
                .isDefault(false)
                .build();
    }
}
