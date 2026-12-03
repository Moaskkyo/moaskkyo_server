package com.moaskkyo.server.domain.school.service;

import com.moaskkyo.server.domain.admin.domain.repository.AdminRepository;
import com.moaskkyo.server.domain.school.presentation.dto.response.GetAdminSchoolResponse;
import com.moaskkyo.server.global.error.BusinessException;
import com.moaskkyo.server.global.error.ErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class GetAdminSchoolService {

    private final AdminRepository adminRepository;

    @Transactional(readOnly = true)
    public GetAdminSchoolResponse execute(Long adminId) {
        return adminRepository.findSchoolByAdminId(adminId)
                .map(GetAdminSchoolResponse::from)
                .orElseThrow(() -> new BusinessException(ErrorCode.SCHOOL_NOT_FOUND));
    }
}
