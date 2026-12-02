package com.moaskkyo.server.domain.place.service;

import com.moaskkyo.server.domain.admin.domain.repository.AdminRepository;
import com.moaskkyo.server.domain.place.domain.repository.PlaceRepository;
import com.moaskkyo.server.domain.place.presentation.dto.response.PlaceResponse;
import com.moaskkyo.server.global.error.BusinessException;
import com.moaskkyo.server.global.error.ErrorCode;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class GetPlaceListService {

    private final AdminRepository adminRepository;
    private final PlaceRepository placeRepository;

    @Transactional(readOnly = true)
    public List<PlaceResponse> execute(Long adminId) {
        Long schoolId = adminRepository.findSchoolIdByAdminId(adminId)
                .orElseThrow(() -> new BusinessException(ErrorCode.UNAUTHORIZED));

        return placeRepository.findAllBySchoolSchoolIdOrderByPlaceIdAsc(schoolId).stream()
                .map(PlaceResponse::from)
                .toList();
    }
}
