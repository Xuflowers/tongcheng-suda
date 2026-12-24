package com.tongcheng.suda.service.impl;

import com.tongcheng.suda.common.BusinessException;
import com.tongcheng.suda.common.JwtUtil;
import com.tongcheng.suda.common.UserContext;
import com.tongcheng.suda.dto.LoginDTO;
import com.tongcheng.suda.dto.RegisterDTO;
import com.tongcheng.suda.dto.RiderRegisterDTO;
import com.tongcheng.suda.entity.RiderProfile;
import com.tongcheng.suda.entity.User;
import com.tongcheng.suda.mapper.RiderProfileMapper;
import com.tongcheng.suda.mapper.UserMapper;
import com.tongcheng.suda.service.AuthService;
import com.tongcheng.suda.vo.LoginVO;
import com.tongcheng.suda.vo.UserVO;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

/**
 * 账号认证业务实现。
 * 密码统一使用 BCrypt 加密，登录失败不区分“账号不存在”与“密码错误”，避免撞库探测。
 */
@Service
public class AuthServiceImpl implements AuthService {

    private static final String ROLE_USER = "USER";
    private static final String ROLE_RIDER = "RIDER";
    private static final String AUDIT_PENDING = "PENDING";
    private static final int STATUS_ENABLED = 1;

    private final UserMapper userMapper;
    private final RiderProfileMapper riderProfileMapper;
    private final JwtUtil jwtUtil;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public AuthServiceImpl(UserMapper userMapper, RiderProfileMapper riderProfileMapper, JwtUtil jwtUtil) {
        this.userMapper = userMapper;
        this.riderProfileMapper = riderProfileMapper;
        this.jwtUtil = jwtUtil;
    }

    @Override
    public Long register(RegisterDTO dto) {
        assertPhoneAvailable(dto.getPhone());
        User user = new User();
        user.setPhone(dto.getPhone());
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        user.setNickname(StringUtils.hasText(dto.getNickname()) ? dto.getNickname() : defaultNickname(dto.getPhone()));
        user.setRole(ROLE_USER);
        user.setStatus(STATUS_ENABLED);
        userMapper.insert(user);
        return user.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long registerRider(RiderRegisterDTO dto) {
        assertPhoneAvailable(dto.getPhone());
        User user = new User();
        user.setPhone(dto.getPhone());
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        user.setNickname(StringUtils.hasText(dto.getNickname()) ? dto.getNickname() : dto.getRealName());
        user.setRole(ROLE_RIDER);
        user.setStatus(STATUS_ENABLED);
        userMapper.insert(user);

        RiderProfile profile = new RiderProfile();
        profile.setUserId(user.getId());
        profile.setRealName(dto.getRealName());
        profile.setIdCard(dto.getIdCard().toUpperCase());
        profile.setHealthCertNo(StringUtils.hasText(dto.getHealthCertNo()) ? dto.getHealthCertNo() : "");
        profile.setAuditStatus(AUDIT_PENDING);
        profile.setAcceptEnabled(0);
        profile.setAcceptCount(0);
        profile.setViolationCount(0);
        riderProfileMapper.insert(profile);
        return user.getId();
    }

    @Override
    public LoginVO login(LoginDTO dto) {
        User user = userMapper.selectByPhone(dto.getPhone());
        if (user == null || !passwordEncoder.matches(dto.getPassword(), user.getPassword())) {
            throw new BusinessException(400, "手机号或密码错误");
        }
        if (user.getStatus() == null || user.getStatus() != STATUS_ENABLED) {
            throw new BusinessException(403, "账号已被禁用，请联系平台管理员");
        }
        String auditStatus = null;
        if (ROLE_RIDER.equals(user.getRole())) {
            RiderProfile profile = riderProfileMapper.selectByUserId(user.getId());
            auditStatus = profile == null ? AUDIT_PENDING : profile.getAuditStatus();
        }
        return LoginVO.builder()
                .userId(user.getId())
                .token(jwtUtil.generate(user.getId(), user.getRole()))
                .role(user.getRole())
                .nickname(user.getNickname())
                .auditStatus(auditStatus)
                .build();
    }

    @Override
    public UserVO currentUser() {
        User user = userMapper.selectById(UserContext.requireUserId());
        if (user == null) {
            throw new BusinessException(401, "账号不存在或已注销");
        }
        UserVO.UserVOBuilder builder = UserVO.builder()
                .id(user.getId())
                .phone(user.getPhone())
                .nickname(user.getNickname())
                .role(user.getRole());
        if (ROLE_RIDER.equals(user.getRole())) {
            RiderProfile profile = riderProfileMapper.selectByUserId(user.getId());
            if (profile != null) {
                builder.auditStatus(profile.getAuditStatus()).acceptEnabled(profile.getAcceptEnabled());
            }
        }
        return builder.build();
    }

    private void assertPhoneAvailable(String phone) {
        if (userMapper.selectByPhone(phone) != null) {
            throw new BusinessException(400, "该手机号已注册，请直接登录");
        }
    }

    private String defaultNickname(String phone) {
        return "用户" + phone.substring(phone.length() - 4);
    }
}
