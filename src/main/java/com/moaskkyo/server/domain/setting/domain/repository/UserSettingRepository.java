package com.moaskkyo.server.domain.setting.domain.repository;

import com.moaskkyo.server.domain.user.domain.UserSetting;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserSettingRepository extends JpaRepository<UserSetting, Long> {

    Optional<UserSetting> findByUserUserId(Long userId);
}
