package com.moaskkyo.server.domain.user.presentation.dto.request;

import com.moaskkyo.server.global.validation.ValidMonthDay;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@Builder
public class SignUpRequest {

    private String inviteCode;

    @NotBlank(message = "이름을 입력해 주세요.")
    @Size(max = 255, message = "이름이 너무 길어요.")
    private String name;

    @NotNull(message = "학년을 입력해 주세요.")
    @Min(value = 1, message = "학년은 1~3 사이여야 합니다.")
    @Max(value = 3, message = "학년은 1~3 사이여야 합니다.")
    private Integer grade;

    @NotNull(message = "반을 입력해 주세요.")
    @Min(value = 1, message = "반은 1~20 사이여야 합니다.")
    @Max(value = 20, message = "반은 1~20 사이여야 합니다.")
    private Integer classNumber;

    @NotNull(message = "번호를 입력해 주세요.")
    @Min(value = 1, message = "번호는 1~40 사이여야 합니다.")
    @Max(value = 40, message = "번호는 1~40 사이여야 합니다.")
    private Integer studentNumber;

    @NotBlank(message = "전화번호를 입력해 주세요.")
    @Pattern(regexp = "^010-?\\d{4}-?\\d{4}$", message = "전화번호 형식이 올바르지 않습니다.")
    private String phoneNumber;

    @NotBlank(message = "비밀번호를 입력해 주세요.")
    private String password;

    @NotBlank(message = "생일을 입력해 주세요.")
    @ValidMonthDay(message = "생일 형식이 올바르지 않습니다.")
    private String birthday;
}
