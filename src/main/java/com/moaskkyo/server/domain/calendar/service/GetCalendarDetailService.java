package com.moaskkyo.server.domain.calendar.service;

import com.moaskkyo.server.domain.admin.domain.Admin;
import com.moaskkyo.server.domain.admin.domain.repository.AdminRepository;
import com.moaskkyo.server.domain.assessment.domain.Assessment;
import com.moaskkyo.server.domain.assessment.domain.repository.AssessmentRepository;
import com.moaskkyo.server.domain.calendar.domain.Academic;
import com.moaskkyo.server.domain.calendar.domain.repository.AcademicRepository;
import com.moaskkyo.server.domain.calendar.domain.repository.CalendarDetailRepository;
import com.moaskkyo.server.domain.calendar.presentation.dto.response.GetCalendarDetailResponse;
import com.moaskkyo.server.domain.school.domain.School;
import com.moaskkyo.server.domain.user.domain.User;
import com.moaskkyo.server.domain.user.domain.repository.UserRepository;
import com.moaskkyo.server.global.auth.Role;
import com.moaskkyo.server.global.error.BusinessException;
import com.moaskkyo.server.global.error.ErrorCode;
import java.util.Objects;
import java.util.stream.Stream;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class GetCalendarDetailService {

    private final UserRepository userRepository;
    private final AdminRepository adminRepository;
    private final AssessmentRepository assessmentRepository;
    private final AcademicRepository academicRepository;
    private final CalendarDetailRepository calendarDetailRepository;

    @Transactional(readOnly = true)
    public GetCalendarDetailResponse execute(Long userId, Role role,
                                             Long assessmentId, Long academicId, String neisKey) {
        // 학생과 관리자만 조회할 수 있다.
        if (role != Role.STUDENT && role != Role.ADMIN) {
            throw new BusinessException(ErrorCode.FORBIDDEN);
        }
        // 식별값은 정확히 하나만 받는다.
        if (Stream.of(assessmentId, academicId, neisKey).filter(Objects::nonNull).count() != 1
                || (neisKey != null && neisKey.isBlank())) {
            throw new BusinessException(ErrorCode.VALIDATION_FAILED);
        }

        // NEIS 메모는 작성한 학생 본인만 볼 수 있다. 메모가 없으면 content가 null인 응답을 준다.
        if (neisKey != null) {
            if (role != Role.STUDENT) {
                throw new BusinessException(ErrorCode.FORBIDDEN);
            }
            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));
            return calendarDetailRepository.findByUserAndNeisKey(user, neisKey)
                    .map(detail -> GetCalendarDetailResponse.builder()
                            .calendarDetailId(detail.getCalendarDetailId())
                            .content(detail.getContent())
                            .build())
                    .orElseGet(() -> GetCalendarDetailResponse.builder().build());
        }

        // 수행평가·등록 학사일정은 같은 학교면 볼 수 있다. 다른 학교 일정은 없는 일정과 같은 404로 응답한다.
        School school = resolveSchool(userId, role);
        // content가 비어 있는 일정도 있으므로 일정을 먼저 찾은 뒤 content를 꺼낸다. (map으로 꺼내면 null이 404가 된다)
        String content = assessmentId != null
                ? assessmentRepository.findById(assessmentId)
                        .filter(assessment -> assessment.getSchool().getSchoolId().equals(school.getSchoolId()))
                        .orElseThrow(() -> new BusinessException(ErrorCode.CALENDAR_SCHEDULE_NOT_FOUND))
                        .getContent()
                : academicRepository.findById(academicId)
                        .filter(academic -> academic.getSchool().getSchoolId().equals(school.getSchoolId()))
                        .orElseThrow(() -> new BusinessException(ErrorCode.CALENDAR_SCHEDULE_NOT_FOUND))
                        .getContent();
        return GetCalendarDetailResponse.builder()
                .content(content)
                .build();
    }

    // 관리자 토큰의 sub는 admin_id라 admin 테이블에서 학교를 찾는다.
    private School resolveSchool(Long userId, Role role) {
        if (role == Role.ADMIN) {
            return adminRepository.findById(userId)
                    .map(Admin::getSchool)
                    .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));
        }
        return userRepository.findById(userId)
                .map(User::getSchool)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));
    }
}
