package com.tongcheng.suda.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 骑手注册入参：注册后进入待审核状态，审核通过并开启接单开关才能抢单。
 */
@Data
public class RiderRegisterDTO {

    @NotBlank(message = "请输入手机号")
    @Pattern(regexp = "^1\\d{10}$", message = "手机号格式不正确")
    private String phone;

    @NotBlank(message = "请输入密码")
    @Size(min = 6, max = 20, message = "密码长度需为 6~20 位")
    private String password;

    @Size(max = 20, message = "昵称最长 20 个字符")
    private String nickname;

    @NotBlank(message = "请输入真实姓名")
    @Size(max = 50, message = "姓名最长 50 个字符")
    private String realName;

    @NotBlank(message = "请输入身份证号")
    @Pattern(regexp = "^\\d{17}[\\dXx]$", message = "身份证号格式不正确")
    private String idCard;

    @Size(max = 50, message = "健康证号最长 50 个字符")
    private String healthCertNo;
}
