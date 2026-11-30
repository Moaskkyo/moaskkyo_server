package com.moaskkyo.server.domain.dday.domain.repository;

import com.moaskkyo.server.domain.dday.domain.UserDday;
import com.moaskkyo.server.domain.user.domain.User;
import java.time.LocalDate;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserDdayRepository extends JpaRepository<UserDday, Long> {

    boolean existsByUserAndTitleAndTargetDate(User user, String title, LocalDate targetDate);

    // 남의 D-day를 지우지 못하도록 본인 것만 찾는다.
    Optional<UserDday> findByUserDdayIdAndUser(Long userDdayId, User user);
}
