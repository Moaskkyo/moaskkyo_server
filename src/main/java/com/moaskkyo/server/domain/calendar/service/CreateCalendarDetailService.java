package com.moaskkyo.server.domain.calendar.service;

import com.moaskkyo.server.domain.calendar.domain.CalendarDetail;
import com.moaskkyo.server.domain.calendar.domain.repository.CalendarDetailRepository;
import com.moaskkyo.server.domain.calendar.presentation.dto.request.CreateCalendarDetailRequest;
import com.moaskkyo.server.domain.user.domain.User;
import com.moaskkyo.server.domain.user.domain.repository.UserRepository;
import com.moaskkyo.server.global.auth.Role;
import com.moaskkyo.server.global.error.BusinessException;
import com.moaskkyo.server.global.error.ErrorCode;
import java.util.regex.Pattern;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CreateCalendarDetailService {

    // yyyyMMdd_제목. 형식만 확인하고, 해당 NEIS 일정이 실제로 있는지는 확인하지 않는다.
    private static final Pattern NEIS_KEY_PATTERN =
            Pattern.compile("\\d{4}(0[1-9]|1[0-2])(0[1-9]|[12]\\d|3[01])_.*\\S.*");

    private final UserRepository userRepository;
    private final CalendarDetailRepository calendarDetailRepository;

    @Transactional
    public void execute(Long userId, Role role, CreateCalendarDetailRequest request) {
        // 메모는 학생만 등록할 수 있다.
        if (role != Role.STUDENT) {
            throw new BusinessException(ErrorCode.FORBIDDEN);
        }

        String neisKey = request.getNeisKey();
        String content = request.getContent();
        if (neisKey == null
                || neisKey.length() > CalendarDetail.NEIS_KEY_MAX_LENGTH
                || !NEIS_KEY_PATTERN.matcher(neisKey).matches()
                || content == null
                || content.isBlank()
                || content.length() > CalendarDetail.CONTENT_MAX_LENGTH) {
            throw new BusinessException(ErrorCode.VALIDATION_FAILED);
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));
        // 동시에 들어온 중복 요청은 유니크 제약(uk_calendar_detail_user_neis_key)이 막고 같은 409로 응답한다.
        if (calendarDetailRepository.existsByUserAndNeisKey(user, neisKey)) {
            throw new BusinessException(ErrorCode.CALENDAR_DETAIL_ALREADY_EXISTS);
        }

        calendarDetailRepository.save(CalendarDetail.builder()
                .user(user)
                .neisKey(neisKey)
                .content(content)
                .build());
    }
}
