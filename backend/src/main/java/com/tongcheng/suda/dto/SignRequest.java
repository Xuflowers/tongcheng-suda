package com.tongcheng.suda.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 签收入参：收件人提供的 4 位签收码。
 */
@Data
public class SignRequest {

    @NotBlank(message = "签收码不能为空")
    private String signCode;
}
