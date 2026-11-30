package com.moaskkyo.server.domain.dday.domain.repository;

import com.moaskkyo.server.domain.dday.domain.UserDday;
import com.moaskkyo.server.domain.user.domain.User;
import java.time.LocalDate;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserDdayRepository extends JpaRepository<UserDday, Long> {

    boolean existsByUserAndTitleAndTargetDate(User user, String title, LocalDate targetDate);
}
