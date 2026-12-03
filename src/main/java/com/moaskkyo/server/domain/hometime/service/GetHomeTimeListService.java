package com.moaskkyo.server.domain.hometime.service;

import com.moaskkyo.server.domain.admin.domain.repository.AdminRepository;
import com.moaskkyo.server.domain.hometime.domain.repository.HomeTimeRepository;
import com.moaskkyo.server.domain.hometime.presentation.dto.response.GetHomeTimeListResponse;
import com.moaskkyo.server.domain.hometime.presentation.dto.response.HomeTimeSummaryResponse;
import com.moaskkyo.server.global.error.BusinessException;
import com.moaskkyo.server.global.error.ErrorCode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class GetHomeTimeListService {

    // 달력 한 화면(6주) 범위까지 조회한다.
    private static final int MAX_RANGE_DAYS = 42;

    private final AdminRepository adminRepository;
    private final HomeTimeRepository homeTimeRepository;

    @Transactional(readOnly = true)
    public GetHomeTimeListResponse execute(Long adminId, LocalDate startDate, LocalDate endDate) {
        if (startDate.isAfter(endDate) || ChronoUnit.DAYS.between(startDate, endDate) >= MAX_RANGE_DAYS) {
            throw new BusinessException(ErrorCode.INVALID_DATE_RANGE);
        }
        Long schoolId = adminRepository.findSchoolIdByAdminId(adminId)
                .orElseThrow(() -> new BusinessException(ErrorCode.ADMIN_NOT_FOUND));

        return GetHomeTimeListResponse.builder()
                .items(homeTimeRepository.findAllBySchoolSchoolIdAndDateBetweenOrderByDateAsc(schoolId, startDate, endDate)
                        .stream()
                        .map(HomeTimeSummaryResponse::from)
                        .toList())
                .build();
    }
}
