package com.moaskkyo.server.domain.dday.service;

import com.moaskkyo.server.domain.dday.domain.repository.UserDdayRepository;
import com.moaskkyo.server.domain.dday.presentation.dto.response.GetMyDdayListResponse;
import com.moaskkyo.server.domain.dday.presentation.dto.response.MyDdaySummaryResponse;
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
public class GetMyDdayListService {

    private final UserRepository userRepository;
    private final UserDdayRepository userDdayRepository;
    private final Clock clock;

    @Transactional(readOnly = true)
    public GetMyDdayListResponse execute(Long userId, Role role) {
        // D-day는 개인 설정이라 학생만 조회할 수 있다.
        if (role != Role.STUDENT) {
            throw new BusinessException(ErrorCode.FORBIDDEN_ROLE);
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));
        // 날짜가 바뀌면 남은 일수도 같이 바뀌므로 응답에 기준 날짜를 함께 내려준다.
        LocalDate today = LocalDate.now(clock);

        return GetMyDdayListResponse.builder()
                .serverDate(today)
                .ddays(userDdayRepository.findAllByUserFrom(user, today).stream()
                        .map(dday -> MyDdaySummaryResponse.builder()
                                .ddayId(dday.getUserDdayId())
                                .title(dday.getTitle())
                                .targetDate(dday.getTargetDate())
                                .remainingDays((int) ChronoUnit.DAYS.between(today, dday.getTargetDate()))
                                .build())
                        .toList())
                .build();
    }
}
