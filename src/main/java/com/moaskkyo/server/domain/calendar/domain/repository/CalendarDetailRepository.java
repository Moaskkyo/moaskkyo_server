package com.moaskkyo.server.domain.calendar.domain.repository;

import com.moaskkyo.server.domain.calendar.domain.CalendarDetail;
import com.moaskkyo.server.domain.user.domain.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CalendarDetailRepository extends JpaRepository<CalendarDetail, Long> {

    boolean existsByUserAndNeisKey(User user, String neisKey);
}
