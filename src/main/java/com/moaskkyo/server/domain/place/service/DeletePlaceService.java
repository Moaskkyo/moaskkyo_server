package com.moaskkyo.server.domain.place.service;

import com.moaskkyo.server.domain.admin.domain.repository.AdminRepository;
import com.moaskkyo.server.domain.place.domain.Place;
import com.moaskkyo.server.domain.place.domain.PlaceType;
import com.moaskkyo.server.domain.place.domain.repository.PlaceRepository;
import com.moaskkyo.server.domain.school.domain.School;
import com.moaskkyo.server.domain.school.domain.repository.SchoolRepository;
import com.moaskkyo.server.domain.teacher.domain.repository.TeacherRepository;
import com.moaskkyo.server.global.error.BusinessException;
import com.moaskkyo.server.global.error.ErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class DeletePlaceService {

    private final AdminRepository adminRepository;
    private final SchoolRepository schoolRepository;
    private final PlaceRepository placeRepository;
    private final TeacherRepository teacherRepository;

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public void execute(Long adminId, Long placeId) {
        Long schoolId = adminRepository.findSchoolIdByAdminId(adminId)
                .orElseThrow(() -> new BusinessException(ErrorCode.UNAUTHORIZED));
        School school = schoolRepository.findByIdForUpdate(schoolId)
                .orElseThrow(() -> new BusinessException(ErrorCode.SCHOOL_NOT_FOUND));
        Place place = placeRepository.findByPlaceIdAndSchoolAndType(placeId, school, PlaceType.TEACHER_OFFICE)
                .orElseThrow(() -> new BusinessException(ErrorCode.PLACE_NOT_FOUND));

        teacherRepository.clearPlace(place);
        placeRepository.delete(place);
    }
}
