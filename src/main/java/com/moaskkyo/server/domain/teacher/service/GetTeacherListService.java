package com.moaskkyo.server.domain.teacher.service;

import com.moaskkyo.server.domain.admin.domain.repository.AdminRepository;
import com.moaskkyo.server.domain.place.domain.Place;
import com.moaskkyo.server.domain.place.domain.PlaceType;
import com.moaskkyo.server.domain.place.domain.repository.PlaceRepository;
import com.moaskkyo.server.domain.school.domain.repository.SchoolRepository;
import com.moaskkyo.server.domain.subject.domain.Subject;
import com.moaskkyo.server.domain.teacher.domain.Teacher;
import com.moaskkyo.server.domain.teacher.domain.repository.TeacherRepository;
import com.moaskkyo.server.domain.teacher.presentation.dto.response.GetTeacherListResponse;
import com.moaskkyo.server.global.error.BusinessException;
import com.moaskkyo.server.global.error.ErrorCode;
import com.moaskkyo.server.global.error.ErrorResponse.FieldErrorDetail;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class GetTeacherListService {

    private final AdminRepository adminRepository;
    private final SchoolRepository schoolRepository;
    private final PlaceRepository placeRepository;
    private final TeacherRepository teacherRepository;

    @Transactional(readOnly = true)
    public GetTeacherListResponse execute(Long adminId, String name, Integer floor) {
        Long schoolId = adminRepository.findSchoolIdByAdminId(adminId)
                .orElseThrow(() -> new BusinessException(ErrorCode.ADMIN_NOT_FOUND));
        if (!schoolRepository.existsById(schoolId)) {
            throw new BusinessException(ErrorCode.SCHOOL_NOT_FOUND);
        }

        if (floor != null
                && !placeRepository.existsBySchoolSchoolIdAndTypeAndFloor(schoolId, PlaceType.TEACHER_OFFICE, floor)) {
            ErrorCode code = ErrorCode.VALIDATION_FAILED;
            throw new BusinessException(code, code.getMessage(),
                    List.of(new FieldErrorDetail("floor", "소속 학교의 교무실 층을 선택해 주세요.")));
        }

        String namePrefix = name == null || name.isBlank() ? null : name;
        List<GetTeacherListResponse.Item> items = teacherRepository.findAllForAdmin(schoolId, namePrefix, floor)
                .stream()
                .map(this::toItem)
                .toList();
        return new GetTeacherListResponse(items);
    }

    private GetTeacherListResponse.Item toItem(Teacher teacher) {
        Subject subject = teacher.getSubject();
        Place place = teacher.getPlace();

        return new GetTeacherListResponse.Item(
                teacher.getTeacherId(),
                teacher.getOriginalName(),
                teacher.getDisplayName(),
                subject == null ? null : subject.getSubjectId(),
                subject == null ? null : subject.getName(),
                place == null ? null : place.getPlaceId(),
                place == null ? null : place.getFloor(),
                place == null ? null : place.getName());
    }
}
