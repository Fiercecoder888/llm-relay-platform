package com.zhaohb.llmrelayserver.config;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zhaohb.llmrelayserver.mapper.SysRoleMapper;
import com.zhaohb.llmrelayserver.mapper.SysUserRoleMapper;
import com.zhaohb.llmrelayserver.model.entity.ModelPricing;
import com.zhaohb.llmrelayserver.model.entity.SysRole;
import com.zhaohb.llmrelayserver.model.entity.SysUser;
import com.zhaohb.llmrelayserver.model.entity.SysUserRole;
import com.zhaohb.llmrelayserver.service.ModelPricingService;
import com.zhaohb.llmrelayserver.service.UserAccountService;
import com.zhaohb.llmrelayserver.service.SysUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {
    private final SysUserService sysUserService;
    private final SysRoleMapper sysRoleMapper;
    private final SysUserRoleMapper sysUserRoleMapper;
    private final PasswordEncoder passwordEncoder;
    private final UserAccountService userAccountService;
    private final ModelPricingService modelPricingService;

    @Override
    public void run(String... args) {
        SysRole adminRole = ensureAdminRole();
        SysUser adminUser = ensureAdminUser();
        ensureUserRole(adminUser.getId(), adminRole.getId());
        userAccountService.ensureAccount(adminUser.getId());
        ensureDefaultPricing();
    }

    private void ensureDefaultPricing() {
        if (modelPricingService.getActivePricing("gpt-4o-mini") != null) {
            return;
        }
        ModelPricing pricing = new ModelPricing();
        pricing.setModel("gpt-4o-mini");
        pricing.setInputPricePer1k(new BigDecimal("0.00015"));
        pricing.setOutputPricePer1k(new BigDecimal("0.00060"));
        pricing.setCurrency("USD");
        pricing.setStatus(1);
        modelPricingService.save(pricing);
    }

    private SysRole ensureAdminRole() {
        SysRole role = sysRoleMapper.selectOne(new LambdaQueryWrapper<SysRole>().eq(SysRole::getRoleCode, "ROLE_ADMIN"));
        if (role != null) {
            return role;
        }
        role = new SysRole();
        role.setId(1L);
        role.setRoleCode("ROLE_ADMIN");
        role.setRoleName("管理员");
        role.setStatus(1);
        sysRoleMapper.insert(role);
        return role;
    }

    private SysUser ensureAdminUser() {
        SysUser user = sysUserService.findByUsername("admin");
        if (user != null) {
            return user;
        }
        user = new SysUser();
        user.setId(1L);
        user.setUsername("admin");
        user.setPassword(passwordEncoder.encode("123456"));
        user.setNickname("超级管理员");
        user.setStatus(1);
        sysUserService.save(user);
        return user;
    }

    private void ensureUserRole(Long userId, Long roleId) {
        SysUserRole userRole = sysUserRoleMapper.selectOne(
                new LambdaQueryWrapper<SysUserRole>().eq(SysUserRole::getUserId, userId).eq(SysUserRole::getRoleId, roleId)
        );
        if (userRole != null) {
            return;
        }
        userRole = new SysUserRole();
        userRole.setId(1L);
        userRole.setUserId(userId);
        userRole.setRoleId(roleId);
        sysUserRoleMapper.insert(userRole);
    }
}
