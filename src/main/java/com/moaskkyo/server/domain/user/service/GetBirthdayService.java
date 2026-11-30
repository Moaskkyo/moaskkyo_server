package com.moaskkyo.server.domain.user.service;

import com.moaskkyo.server.domain.user.domain.User;
import com.moaskkyo.server.domain.user.domain.repository.UserRepository;
import com.moaskkyo.server.domain.user.presentation.dto.response.BirthdayResponse;
import com.moaskkyo.server.global.error.BusinessException;
import com.moaskkyo.server.global.error.ErrorCode;
import java.time.Clock;
import java.time.LocalDate;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class GetBirthdayService {

    private final UserRepository userRepository;
    private final Clock clock;

    @Transactional(readOnly = true)
    public BirthdayResponse execute(Long userId) {

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException(ErrorCode.UNAUTHORIZED));
        return BirthdayResponse.builder()
                .isBirthday(user.isBirthday(LocalDate.now(clock)))
                .name(user.getName())
                .build();
    }
}
