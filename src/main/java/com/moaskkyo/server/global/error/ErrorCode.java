package com.moaskkyo.server.global.error;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

@Getter
@RequiredArgsConstructor
public enum ErrorCode {

    INVALID_INVITE_CODE(HttpStatus.BAD_REQUEST, "초대 코드가 올바르지 않아요. 선생님께 다시 확인해 주세요."),
    VALIDATION_FAILED(HttpStatus.BAD_REQUEST, "입력한 정보를 확인해 주세요."),
    PHONE_ALREADY_REGISTERED(HttpStatus.CONFLICT, "이미 가입된 전화번호예요. 로그인해 주세요."),
    STUDENT_NUMBER_ALREADY_REGISTERED(HttpStatus.CONFLICT, "이미 가입된 학번이에요. 학년, 반, 번호를 확인해 주세요."),
    INVALID_CREDENTIALS(HttpStatus.UNAUTHORIZED, "전화번호 또는 비밀번호가 일치하지 않아요"),
    INVALID_CURRENT_PASSWORD(HttpStatus.BAD_REQUEST, "현재 비밀번호가 일치하지 않습니다."),
    INVALID_REFRESH_TOKEN(HttpStatus.UNAUTHORIZED, "다시 로그인해 주세요."),
    UNAUTHORIZED(HttpStatus.UNAUTHORIZED, "로그인이 필요해요."),

    INVALID_DATE_RANGE(HttpStatus.BAD_REQUEST, "조회 기간을 확인해 주세요."),
    USER_NOT_FOUND(HttpStatus.NOT_FOUND, "사용자 정보를 찾을 수 없어요."),
    ADMIN_NOT_FOUND(HttpStatus.NOT_FOUND, "관리자 정보를 찾을 수 없어요."),
    SCHOOL_NOT_FOUND(HttpStatus.NOT_FOUND, "소속 학교를 찾을 수 없어요."),
    SUBJECT_NOT_FOUND(HttpStatus.NOT_FOUND, "소속 학교에서 과목을 찾을 수 없어요."),
    TEACHER_NOT_FOUND(HttpStatus.NOT_FOUND, "소속 학교에서 선생님을 찾을 수 없어요."),
    PLACE_NOT_FOUND(HttpStatus.NOT_FOUND, "교무실을 찾을 수 없어요. 장소 관리에서 먼저 등록해 주세요."),
    CALENDAR_SETTING_NOT_FOUND(HttpStatus.NOT_FOUND, "캘린더 설정을 찾을 수 없어요."),
    CALENDAR_SCHEDULE_NOT_FOUND(HttpStatus.NOT_FOUND, "일정을 찾을 수 없어요."),
    CALENDAR_DETAIL_NOT_FOUND(HttpStatus.NOT_FOUND, "메모를 찾을 수 없어요."),
    HOME_TIME_NOT_FOUND(HttpStatus.NOT_FOUND, "하교 시간을 찾을 수 없어요."),
    ASSESSMENT_NOT_FOUND(HttpStatus.NOT_FOUND, "수행평가를 찾을 수 없어요."),
    CALENDAR_DETAIL_ALREADY_EXISTS(HttpStatus.CONFLICT, "이미 메모를 등록한 일정이에요."),
    PLACE_ALREADY_EXISTS(HttpStatus.CONFLICT, "같은 층에 같은 이름의 교무실이 이미 있어요."),
    TEACHER_SAME_NAME_EXISTS(HttpStatus.CONFLICT, "같은 이름의 선생님이 이미 있어요. 다른 분인지 확인해 주세요."),
    TEACHER_SAME_NAME_LIMIT_REACHED(HttpStatus.CONFLICT, "같은 이름으로 등록할 수 있는 선생님 수를 초과했어요."),
    USER_DDAY_NOT_FOUND(HttpStatus.NOT_FOUND, "D-day를 찾을 수 없어요."),
    USER_DDAY_ALREADY_EXISTS(HttpStatus.CONFLICT, "이미 D-day로 등록한 일정이에요."),
    HOME_TIME_ALREADY_EXISTS(HttpStatus.CONFLICT, "이미 하교 시간을 등록한 날짜예요."),
    EXTERNAL_API_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, "일정 정보를 불러오지 못했어요. 잠시 후 다시 시도해 주세요."),

    FORBIDDEN(HttpStatus.FORBIDDEN, "접근할 수 없어요."),
    FORBIDDEN_ROLE(HttpStatus.FORBIDDEN, "학생 계정만 사용할 수 있어요."),
    INVALID_IMAGE_TYPE(HttpStatus.BAD_REQUEST, "PNG, JPG, GIF, WEBP 파일만 올릴 수 있어요"),
    IMAGE_TOO_LARGE(HttpStatus.valueOf(413), "이미지 용량이 너무 커요. 더 작은 이미지를 올려 주세요."),
    INTERNAL_SERVER_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, "서버에 문제가 생겼어요. 잠시 후 다시 시도해 주세요.");

    private final HttpStatus status;
    private final String message;
}
