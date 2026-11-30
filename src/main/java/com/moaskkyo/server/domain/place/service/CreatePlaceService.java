package com.moaskkyo.server.domain.place.service;

import com.moaskkyo.server.domain.admin.domain.repository.AdminRepository;
import com.moaskkyo.server.domain.place.domain.Place;
import com.moaskkyo.server.domain.place.domain.PlaceType;
import com.moaskkyo.server.domain.place.domain.repository.PlaceRepository;
import com.moaskkyo.server.domain.place.presentation.dto.request.CreatePlaceRequest;
import com.moaskkyo.server.domain.place.presentation.dto.response.CreatePlaceResponse;
import com.moaskkyo.server.domain.school.domain.School;
import com.moaskkyo.server.domain.school.domain.repository.SchoolRepository;
import com.moaskkyo.server.global.error.BusinessException;
import com.moaskkyo.server.global.error.ErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CreatePlaceService {

    private final AdminRepository adminRepository;
    private final SchoolRepository schoolRepository;
    private final PlaceRepository placeRepository;

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public CreatePlaceResponse execute(Long adminId, CreatePlaceRequest request) {
        Long schoolId = adminRepository.findSchoolIdByAdminId(adminId)
                .orElseThrow(() -> new BusinessException(ErrorCode.UNAUTHORIZED));
        // 선생님 수정과 장소 추가가 같은 교무실을 동시에 생성하지 않도록 한다.
        School school = schoolRepository.findByIdForUpdate(schoolId)
                .orElseThrow(() -> new BusinessException(ErrorCode.SCHOOL_NOT_FOUND));
        PlaceType type = PlaceType.TEACHER_OFFICE;

        if (placeRepository.existsBySchoolAndTypeAndFloorAndName(school, type, request.getFloor(), request.getName())) {
            throw new BusinessException(ErrorCode.PLACE_ALREADY_EXISTS);
        }

        Place place = placeRepository.save(Place.builder()
                .school(school)
                .name(request.getName())
                .floor(request.getFloor())
                .type(type)
                .build());
        return CreatePlaceResponse.from(place);
    }
}
