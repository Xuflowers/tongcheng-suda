package com.tongcheng.suda.vo;

import lombok.Builder;
import lombok.Data;

/**
 * 当前登录用户信息，骑手附带审核状态与接单开关。
 */
@Data
@Builder
public class UserVO {

    private Long id;
    private String phone;
    private String nickname;
    private String role;
    private String auditStatus;
    private Integer acceptEnabled;
}
