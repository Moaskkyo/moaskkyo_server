package com.moaskkyo.server.domain.teacher.service;

import com.moaskkyo.server.domain.place.domain.Place;
import com.moaskkyo.server.domain.place.domain.PlaceType;
import com.moaskkyo.server.domain.school.domain.School;
import com.moaskkyo.server.domain.teacher.domain.Teacher;
import com.moaskkyo.server.domain.teacher.domain.repository.TeacherRepository;
import com.moaskkyo.server.domain.teacher.presentation.dto.response.GetTeacherLocationListResponse;
import com.moaskkyo.server.domain.teacher.presentation.dto.response.TeacherLocationSummaryResponse;
import com.moaskkyo.server.domain.user.domain.User;
import com.moaskkyo.server.domain.user.domain.repository.UserRepository;
import com.moaskkyo.server.global.auth.Role;
import com.moaskkyo.server.global.error.BusinessException;
import com.moaskkyo.server.global.error.ErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class GetTeacherLocationListService {

    private final UserRepository userRepository;
    private final TeacherRepository teacherRepository;

    @Transactional(readOnly = true)
    public GetTeacherLocationListResponse execute(Long userId, Role role) {
        // 학생만 조회할 수 있다.
        if (role != Role.STUDENT) {
            throw new BusinessException(ErrorCode.FORBIDDEN);
        }

        School school = userRepository.findWithSchoolByUserId(userId)
                .map(User::getSchool)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));

        return GetTeacherLocationListResponse.builder()
                .teachers(teacherRepository.findAllWithPlaceBySchoolId(school.getSchoolId()).stream()
                        .map(this::toSummary)
                        .toList())
                .build();
    }

    private TeacherLocationSummaryResponse toSummary(Teacher teacher) {
        // 교무실만 위치로 본다. 이동교실이 배정돼 있으면 위치가 없는 것으로 내린다.
        Place place = teacher.getPlace();
        Place office = place != null && place.getType() == PlaceType.TEACHER_OFFICE ? place : null;

        return TeacherLocationSummaryResponse.builder()
                .teacherId(teacher.getTeacherId())
                .teacherName(teacher.getDisplayName())
                .placeName(office == null ? null : office.getName())
                .floor(office == null ? null : office.getFloor())
                .build();
    }
}
