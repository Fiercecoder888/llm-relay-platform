package com.zhaohb.llmrelayserver.controller;

import com.zhaohb.llmrelayserver.common.ApiResponse;
import com.zhaohb.llmrelayserver.common.exception.BizException;
import com.zhaohb.llmrelayserver.config.JwtProperties;
import com.zhaohb.llmrelayserver.mapper.SysRoleMapper;
import com.zhaohb.llmrelayserver.mapper.SysUserRoleMapper;
import com.zhaohb.llmrelayserver.model.dto.LoginRequest;
import com.zhaohb.llmrelayserver.model.dto.RegisterRequest;
import com.zhaohb.llmrelayserver.model.entity.SysRole;
import com.zhaohb.llmrelayserver.model.entity.SysUser;
import com.zhaohb.llmrelayserver.model.entity.SysUserRole;
import com.zhaohb.llmrelayserver.model.vo.LoginResponse;
import com.zhaohb.llmrelayserver.security.JwtTokenProvider;
import com.zhaohb.llmrelayserver.service.SysUserService;
import com.zhaohb.llmrelayserver.service.UserAccountService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {
    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider jwtTokenProvider;
    private final JwtProperties jwtProperties;
    private final SysUserService sysUserService;
    private final UserAccountService userAccountService;
    private final PasswordEncoder passwordEncoder;
    private final SysRoleMapper sysRoleMapper;
    private final SysUserRoleMapper sysUserRoleMapper;

    @PostMapping("/login")
    public ApiResponse<LoginResponse> login(@RequestBody @Valid LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword())
        );
        String token = jwtTokenProvider.createAccessToken((org.springframework.security.core.userdetails.UserDetails) authentication.getPrincipal());
        LoginResponse response = new LoginResponse(token, "Bearer", jwtProperties.getAccessTokenExpireSeconds());
        return ApiResponse.success(response);
    }

    @PostMapping("/register")
    public ApiResponse<LoginResponse> register(@RequestBody @Valid RegisterRequest request) {
        if (sysUserService.findByUsername(request.getUsername()) != null) {
            throw new BizException(400, "用户名已存在");
        }
        SysUser user = new SysUser();
        user.setUsername(request.getUsername());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setNickname(request.getNickname());
        user.setStatus(1);
        sysUserService.save(user);
        bindUserRole(user.getId());
        userAccountService.ensureAccount(user.getId());
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword())
        );
        String token = jwtTokenProvider.createAccessToken((org.springframework.security.core.userdetails.UserDetails) authentication.getPrincipal());
        LoginResponse response = new LoginResponse(token, "Bearer", jwtProperties.getAccessTokenExpireSeconds());
        return ApiResponse.success(response);
    }

    private void bindUserRole(Long userId) {
        SysRole role = sysRoleMapper.selectOne(new LambdaQueryWrapper<SysRole>().eq(SysRole::getRoleCode, "ROLE_USER"));
        if (role == null) {
            role = new SysRole();
            role.setRoleCode("ROLE_USER");
            role.setRoleName("普通用户");
            role.setStatus(1);
            sysRoleMapper.insert(role);
        }
        SysUserRole existing = sysUserRoleMapper.selectOne(new LambdaQueryWrapper<SysUserRole>()
                .eq(SysUserRole::getUserId, userId).eq(SysUserRole::getRoleId, role.getId()));
        if (existing == null) {
            SysUserRole userRole = new SysUserRole();
            userRole.setUserId(userId);
            userRole.setRoleId(role.getId());
            sysUserRoleMapper.insert(userRole);
        }
    }
}

