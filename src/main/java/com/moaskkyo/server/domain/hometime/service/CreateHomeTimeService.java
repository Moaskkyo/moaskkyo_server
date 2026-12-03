package com.moaskkyo.server.domain.hometime.service;

import com.moaskkyo.server.domain.admin.domain.repository.AdminRepository;
import com.moaskkyo.server.domain.hometime.domain.HomeTime;
import com.moaskkyo.server.domain.hometime.domain.repository.HomeTimeRepository;
import com.moaskkyo.server.domain.hometime.presentation.dto.request.CreateHomeTimeRequest;
import com.moaskkyo.server.domain.hometime.presentation.dto.response.HomeTimeSummaryResponse;
import com.moaskkyo.server.domain.school.domain.School;
import com.moaskkyo.server.global.error.BusinessException;
import com.moaskkyo.server.global.error.ErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CreateHomeTimeService {

    private final AdminRepository adminRepository;
    private final HomeTimeRepository homeTimeRepository;

    @Transactional
    public HomeTimeSummaryResponse execute(Long adminId, CreateHomeTimeRequest request) {
        School school = adminRepository.findSchoolByAdminId(adminId)
                .orElseThrow(() -> new BusinessException(ErrorCode.ADMIN_NOT_FOUND));
        // 하루에 하교 시간은 하나다. 동시에 등록되면 유니크 키(uk_home_time_school_date)가 막는다.
        if (homeTimeRepository.existsBySchoolSchoolIdAndDate(school.getSchoolId(), request.getDate())) {
            throw new BusinessException(ErrorCode.HOME_TIME_ALREADY_EXISTS);
        }

        HomeTime homeTime = homeTimeRepository.save(HomeTime.builder()
                .school(school)
                .date(request.getDate())
                .dismissalTime(request.getDismissalTime())
                .build());
        return HomeTimeSummaryResponse.from(homeTime);
    }
}
