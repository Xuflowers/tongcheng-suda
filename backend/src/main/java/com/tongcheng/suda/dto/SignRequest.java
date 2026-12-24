package com.tongcheng.suda.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

/**
 * 签收入参：收件人提供的 4 位签收码。
 */
@Data
public class SignRequest {

    @NotBlank(message = "签收码不能为空")
    @Pattern(regexp = "^\\d{4}$", message = "签收码为 4 位数字")
    private String signCode;
}
