package com.moaskkyo.server.domain.user.service;

import com.moaskkyo.server.domain.admin.domain.repository.AdminRepository;
import com.moaskkyo.server.domain.calendar.domain.CalendarSetting;
import com.moaskkyo.server.domain.calendar.domain.repository.CalendarSettingRepository;
import com.moaskkyo.server.domain.school.domain.School;
import com.moaskkyo.server.domain.school.domain.repository.SchoolRepository;
import com.moaskkyo.server.domain.user.domain.UserSetting;
import com.moaskkyo.server.domain.setting.domain.repository.UserSettingRepository;
import com.moaskkyo.server.domain.user.domain.User;
import com.moaskkyo.server.domain.user.domain.repository.UserRepository;
import com.moaskkyo.server.domain.user.presentation.dto.request.SignUpRequest;
import com.moaskkyo.server.domain.user.presentation.dto.response.SignUpResponse;
import com.moaskkyo.server.global.auth.IssuedTokens;
import com.moaskkyo.server.global.auth.JwtTokenProvider;
import com.moaskkyo.server.global.auth.Role;
import com.moaskkyo.server.global.error.BusinessException;
import com.moaskkyo.server.global.error.ErrorCode;
import java.time.MonthDay;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class SignUpService {

    private final SchoolRepository schoolRepository;
    private final UserRepository userRepository;
    private final AdminRepository adminRepository;
    private final UserSettingRepository userSettingRepository;
    private final CalendarSettingRepository calendarSettingRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;

    @Transactional
    public SignUpResponse execute(SignUpRequest request) {

        String inviteCode = request.getInviteCode() == null ? "" : request.getInviteCode().trim();
        if (inviteCode.length() != School.JOIN_CODE_LENGTH) {
            throw new BusinessException(ErrorCode.INVALID_INVITE_CODE, "초대 코드가 올바르지 않습니다.");
        }
        School school = schoolRepository.findByJoinCode(inviteCode)
                .orElseThrow(() -> new BusinessException(ErrorCode.INVALID_INVITE_CODE, "초대 코드가 올바르지 않습니다."));

        String phoneNumber = request.getPhoneNumber().replace("-", "");
        if (userRepository.existsByPhoneNumber(phoneNumber) || adminRepository.existsByPhoneNumber(phoneNumber)) {
            throw new BusinessException(ErrorCode.PHONE_ALREADY_REGISTERED);
        }

        if (userRepository.existsBySchoolAndGradeAndClassNumberAndStudentNumber(
                school, request.getGrade(), request.getClassNumber(), request.getStudentNumber())) {
            throw new BusinessException(ErrorCode.STUDENT_NUMBER_ALREADY_REGISTERED);
        }

        User user = User.builder()
                .school(school)
                .name(request.getName().trim())
                .phoneNumber(phoneNumber)
                .password(passwordEncoder.encode(request.getPassword()))
                .grade(request.getGrade())
                .classNumber(request.getClassNumber())
                .studentNumber(request.getStudentNumber())
                .birthday(MonthDay.parse("--" + request.getBirthday()))
                .build();

        userRepository.saveAndFlush(user);
        userSettingRepository.save(UserSetting.createDefault(user));
        calendarSettingRepository.save(CalendarSetting.builder().user(user).build());

        IssuedTokens tokens = jwtTokenProvider.issue(user.getUserId(), Role.STUDENT);
        return SignUpResponse.of(user, tokens);
    }
}
