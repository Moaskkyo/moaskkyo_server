package com.moaskkyo.server.domain.dday.service;

import com.moaskkyo.server.domain.dday.domain.UserDday;
import com.moaskkyo.server.domain.dday.domain.repository.UserDdayRepository;
import com.moaskkyo.server.domain.dday.presentation.dto.request.CreateMyDdayRequest;
import com.moaskkyo.server.domain.dday.presentation.dto.response.CreateMyDdayResponse;
import com.moaskkyo.server.domain.user.domain.User;
import com.moaskkyo.server.domain.user.domain.repository.UserRepository;
import com.moaskkyo.server.global.auth.Role;
import com.moaskkyo.server.global.error.BusinessException;
import com.moaskkyo.server.global.error.ErrorCode;
import java.time.Clock;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CreateMyDdayService {

    private final UserRepository userRepository;
    private final UserDdayRepository userDdayRepository;
    private final Clock clock;

    @Transactional
    public CreateMyDdayResponse execute(Long userId, Role role, CreateMyDdayRequest request) {
        // D-day는 개인 설정이라 학생만 등록할 수 있다.
        if (role != Role.STUDENT) {
            throw new BusinessException(ErrorCode.FORBIDDEN_ROLE);
        }

        // 앞뒤 공백 탓에 같은 일정이 중복으로 등록되지 않도록 다듬어서 쓴다.
        String title = request.getTitle() == null ? null : request.getTitle().strip();
        LocalDate targetDate = request.getTargetDate();
        LocalDate today = LocalDate.now(clock);
        // 지난 일정은 등록하자마자 사라질 D-day라 처음부터 받지 않는다.
        // 담을 수 없는 연도까지 받으면 남은 일수가 int 범위를 넘어 엉뚱한 값이 되므로 함께 막는다.
        if (title == null
                || title.isBlank()
                || title.length() > UserDday.TITLE_MAX_LENGTH
                || targetDate == null
                || targetDate.isBefore(today)
                || targetDate.getYear() > UserDday.TARGET_DATE_MAX_YEAR) {
            throw new BusinessException(ErrorCode.VALIDATION_FAILED);
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));
        // 동시에 들어온 중복 요청은 유니크 제약(uk_user_dday_user_title_target_date)이 막고 같은 409로 응답한다.
        if (userDdayRepository.existsByUserAndTitleAndTargetDate(user, title, targetDate)) {
            throw new BusinessException(ErrorCode.USER_DDAY_ALREADY_EXISTS);
        }

        UserDday dday = userDdayRepository.save(UserDday.builder()
                .user(user)
                .title(title)
                .targetDate(targetDate)
                .build());
        return CreateMyDdayResponse.builder()
                .ddayId(dday.getUserDdayId())
                .title(dday.getTitle())
                .targetDate(dday.getTargetDate())
                .remainingDays((int) ChronoUnit.DAYS.between(today, dday.getTargetDate()))
                .build();
    }
}
