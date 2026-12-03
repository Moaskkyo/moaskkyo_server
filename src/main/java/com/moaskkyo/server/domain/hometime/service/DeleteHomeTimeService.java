package com.moaskkyo.server.domain.hometime.service;

import com.moaskkyo.server.domain.admin.domain.repository.AdminRepository;
import com.moaskkyo.server.domain.hometime.domain.HomeTime;
import com.moaskkyo.server.domain.hometime.domain.repository.HomeTimeRepository;
import com.moaskkyo.server.global.error.BusinessException;
import com.moaskkyo.server.global.error.ErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class DeleteHomeTimeService {

    private final AdminRepository adminRepository;
    private final HomeTimeRepository homeTimeRepository;

    @Transactional
    public void execute(Long adminId, Long homeTimeId) {
        Long schoolId = adminRepository.findSchoolIdByAdminId(adminId)
                .orElseThrow(() -> new BusinessException(ErrorCode.ADMIN_NOT_FOUND));
        HomeTime homeTime = homeTimeRepository.findByHomeTimeIdAndSchoolSchoolId(homeTimeId, schoolId)
                .orElseThrow(() -> new BusinessException(ErrorCode.HOME_TIME_NOT_FOUND));

        homeTimeRepository.delete(homeTime);
    }
}
