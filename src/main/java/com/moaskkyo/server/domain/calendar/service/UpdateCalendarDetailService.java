package com.moaskkyo.server.domain.calendar.service;

import com.moaskkyo.server.domain.calendar.domain.CalendarDetail;
import com.moaskkyo.server.domain.calendar.domain.repository.CalendarDetailRepository;
import com.moaskkyo.server.domain.calendar.presentation.dto.request.UpdateCalendarDetailRequest;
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
public class UpdateCalendarDetailService {

    private final UserRepository userRepository;
    private final CalendarDetailRepository calendarDetailRepository;

    @Transactional
    public void execute(Long userId, Role role, Long calendarDetailId, UpdateCalendarDetailRequest request) {
        // 메모는 학생만 수정할 수 있다.
        if (role != Role.STUDENT) {
            throw new BusinessException(ErrorCode.FORBIDDEN);
        }

        String content = request.getContent();
        if (content == null
                || content.isBlank()
                || content.length() > CalendarDetail.CONTENT_MAX_LENGTH) {
            throw new BusinessException(ErrorCode.VALIDATION_FAILED);
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));
        // 다른 사람의 메모는 없는 메모와 같은 404로 응답한다.
        CalendarDetail calendarDetail = calendarDetailRepository.findByCalendarDetailIdAndUser(calendarDetailId, user)
                .orElseThrow(() -> new BusinessException(ErrorCode.CALENDAR_DETAIL_NOT_FOUND));

        calendarDetail.updateContent(content);
    }
}
