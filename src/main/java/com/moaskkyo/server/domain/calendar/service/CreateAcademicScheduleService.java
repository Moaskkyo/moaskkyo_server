package com.moaskkyo.server.domain.calendar.service;

import com.moaskkyo.server.domain.admin.domain.repository.AdminRepository;
import com.moaskkyo.server.domain.calendar.domain.Academic;
import com.moaskkyo.server.domain.calendar.domain.repository.AcademicRepository;
import com.moaskkyo.server.domain.calendar.presentation.dto.request.CreateAcademicScheduleRequest;
import com.moaskkyo.server.domain.calendar.presentation.dto.response.CreateAcademicScheduleResponse;
import com.moaskkyo.server.domain.school.domain.School;
import com.moaskkyo.server.global.error.BusinessException;
import com.moaskkyo.server.global.error.ErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CreateAcademicScheduleService {

    private final AdminRepository adminRepository;
    private final AcademicRepository academicRepository;

    @Transactional
    public CreateAcademicScheduleResponse execute(Long adminId, CreateAcademicScheduleRequest request) {
        School school = adminRepository.findSchoolByAdminId(adminId)
                .orElseThrow(() -> new BusinessException(ErrorCode.ADMIN_NOT_FOUND));

        Academic academic = academicRepository.save(Academic.builder()
                .school(school)
                .title(request.getTitle())
                .startDate(request.getDate())
                .endDate(request.getDate())
                .content(request.getContent())
                .build());
        return CreateAcademicScheduleResponse.from(academic);
    }
}
