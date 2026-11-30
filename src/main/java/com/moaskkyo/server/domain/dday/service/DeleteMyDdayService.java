package com.moaskkyo.server.domain.dday.service;

import com.moaskkyo.server.domain.dday.domain.UserDday;
import com.moaskkyo.server.domain.dday.domain.repository.UserDdayRepository;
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
public class DeleteMyDdayService {

    private final UserRepository userRepository;
    private final UserDdayRepository userDdayRepository;

    @Transactional
    public void execute(Long userId, Role role, Long ddayId) {
        // D-day는 개인 설정이라 학생만 지울 수 있다.
        if (role != Role.STUDENT) {
            throw new BusinessException(ErrorCode.FORBIDDEN_ROLE);
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));
        // 남의 D-day는 있다는 사실까지 숨기려고 없는 D-day와 같은 404로 응답한다.
        UserDday dday = userDdayRepository.findByUserDdayIdAndUser(ddayId, user)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_DDAY_NOT_FOUND));
        userDdayRepository.delete(dday);
    }
}
