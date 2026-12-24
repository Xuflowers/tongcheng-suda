package com.tongcheng.suda.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 寄件人自助注册入参。
 */
@Data
public class RegisterDTO {

    @NotBlank(message = "请输入手机号")
    @Pattern(regexp = "^1\\d{10}$", message = "手机号格式不正确")
    private String phone;

    @NotBlank(message = "请输入密码")
    @Size(min = 6, max = 20, message = "密码长度需为 6~20 位")
    private String password;

    @Size(max = 20, message = "昵称最长 20 个字符")
    private String nickname;
}
