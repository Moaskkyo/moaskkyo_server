package com.moaskkyo.server.domain.place.service;

import com.moaskkyo.server.domain.admin.domain.repository.AdminRepository;
import com.moaskkyo.server.domain.place.domain.Place;
import com.moaskkyo.server.domain.place.domain.repository.PlaceRepository;
import com.moaskkyo.server.domain.school.domain.School;
import com.moaskkyo.server.domain.school.domain.repository.SchoolRepository;
import com.moaskkyo.server.domain.place.presentation.dto.request.UpdatePlaceRequest;
import com.moaskkyo.server.domain.place.presentation.dto.response.PlaceResponse;
import com.moaskkyo.server.global.error.BusinessException;
import com.moaskkyo.server.global.error.ErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UpdatePlaceService {

    private final AdminRepository adminRepository;
    private final SchoolRepository schoolRepository;
    private final PlaceRepository placeRepository;

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public PlaceResponse execute(Long adminId, Long placeId, UpdatePlaceRequest request) {
        Long schoolId = adminRepository.findSchoolIdByAdminId(adminId)
                .orElseThrow(() -> new BusinessException(ErrorCode.UNAUTHORIZED));
        School school = schoolRepository.findByIdForUpdate(schoolId)
                .orElseThrow(() -> new BusinessException(ErrorCode.SCHOOL_NOT_FOUND));
        Place place = placeRepository.findByPlaceIdAndSchool(placeId, school)
                .orElseThrow(() -> new BusinessException(ErrorCode.PLACE_NOT_FOUND));

        String name = request.getName() == null ? place.getName() : request.getName();
        int floor = request.getFloor() == null ? place.getFloor() : request.getFloor();
        if (placeRepository.existsBySchoolAndFloorAndNameAndPlaceIdNot(school, floor, name, placeId)) {
            throw new BusinessException(ErrorCode.PLACE_ALREADY_EXISTS);
        }
        place.update(name, floor);
        return PlaceResponse.from(place);
    }
}
