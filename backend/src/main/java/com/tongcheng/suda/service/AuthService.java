package com.tongcheng.suda.service;

import com.tongcheng.suda.dto.LoginDTO;
import com.tongcheng.suda.dto.RegisterDTO;
import com.tongcheng.suda.dto.RiderRegisterDTO;
import com.tongcheng.suda.vo.LoginVO;
import com.tongcheng.suda.vo.UserVO;

/**
 * 账号认证业务接口。
 */
public interface AuthService {

    /** 寄件人自助注册，返回新账号 ID */
    Long register(RegisterDTO dto);

    /** 骑手注册，账号与资质同时落库，资质默认待审核 */
    Long registerRider(RiderRegisterDTO dto);

    /** 手机号 + 密码登录，返回令牌 */
    LoginVO login(LoginDTO dto);

    /** 查询当前登录用户信息 */
    UserVO currentUser();
}
