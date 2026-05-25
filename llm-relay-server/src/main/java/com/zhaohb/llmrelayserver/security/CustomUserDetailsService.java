package com.zhaohb.llmrelayserver.security;

import com.zhaohb.llmrelayserver.mapper.SysRoleMapper;
import com.zhaohb.llmrelayserver.model.entity.SysUser;
import com.zhaohb.llmrelayserver.service.SysUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {
    private final SysUserService sysUserService;
    private final SysRoleMapper sysRoleMapper;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        SysUser user = sysUserService.findByUsername(username);
        if (user == null) {
            throw new UsernameNotFoundException("用户不存在");
        }
        List<String> roleCodes = sysRoleMapper.findRoleCodesByUserId(user.getId());
        return User.withUsername(user.getUsername())
                .password(user.getPassword())
                .roles(roleCodes.stream().map(code -> code.replace("ROLE_", "")).toArray(String[]::new))
                .build();
    }
}
