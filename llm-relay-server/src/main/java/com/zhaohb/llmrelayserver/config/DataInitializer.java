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
        // provider, model, input/output price per 1K tokens in USD
        String[][] models = {
            // OpenAI
            {"OpenAI",   "gpt-4o",              "0.00250", "0.01000"},
            {"OpenAI",   "gpt-4o-mini",         "0.00015", "0.00060"},
            {"OpenAI",   "gpt-4-turbo",         "0.01000", "0.03000"},
            {"OpenAI",   "gpt-4",               "0.03000", "0.06000"},
            {"OpenAI",   "gpt-3.5-turbo",       "0.00050", "0.00150"},
            {"OpenAI",   "gpt-3.5-turbo-0125",  "0.00050", "0.00150"},
            {"OpenAI",   "o1",                  "0.01500", "0.06000"},
            {"OpenAI",   "o1-mini",             "0.00300", "0.01200"},
            {"OpenAI",   "o3-mini",             "0.00110", "0.00440"},
            {"OpenAI",   "o4-mini",             "0.00110", "0.00440"},
            // Anthropic
            {"Anthropic","claude-4-opus",       "0.01500", "0.07500"},
            {"Anthropic","claude-4-sonnet",     "0.00300", "0.01500"},
            {"Anthropic","claude-3.5-sonnet",   "0.00300", "0.01500"},
            {"Anthropic","claude-3.5-haiku",    "0.00080", "0.00400"},
            {"Anthropic","claude-3-opus",       "0.01500", "0.07500"},
            {"Anthropic","claude-3-sonnet",     "0.00300", "0.01500"},
            {"Anthropic","claude-3-haiku",      "0.00025", "0.00125"},
            // Google
            {"Google",   "gemini-2.5-pro",      "0.00125", "0.01000"},
            {"Google",   "gemini-2.5-flash",    "0.00015", "0.00060"},
            {"Google",   "gemini-2.0-flash",    "0.00010", "0.00040"},
            {"Google",   "gemini-1.5-pro",      "0.00125", "0.00500"},
            {"Google",   "gemini-1.5-flash",    "0.00008", "0.00030"},
            // DeepSeek
            {"DeepSeek", "deepseek-chat",       "0.00027", "0.00110"},
            {"DeepSeek", "deepseek-reasoner",   "0.00055", "0.00219"},
            {"DeepSeek", "deepseek-v3",         "0.00027", "0.00110"},
            {"DeepSeek", "deepseek-r1",         "0.00055", "0.00219"},
            // Qwen
            {"Qwen",     "qwen-max",            "0.00200", "0.00600"},
            {"Qwen",     "qwen-plus",           "0.00080", "0.00200"},
            {"Qwen",     "qwen-turbo",          "0.00030", "0.00060"},
            {"Qwen",     "qwen2.5-72b",         "0.00060", "0.00200"},
            {"Qwen",     "qwen2.5-7b",          "0.00020", "0.00060"},
            // Llama
            {"Meta",     "llama-3.1-405b",      "0.00200", "0.00600"},
            {"Meta",     "llama-3.1-70b",       "0.00059", "0.00079"},
            {"Meta",     "llama-3.1-8b",        "0.00006", "0.00006"},
            // Mistral
            {"Mistral",  "mistral-large",       "0.00200", "0.00600"},
            {"Mistral",  "mistral-medium",      "0.00085", "0.00255"},
            {"Mistral",  "mistral-small",       "0.00020", "0.00060"},
        };

        for (String[] m : models) {
            if (modelPricingService.getActivePricing(m[1]) != null) {
                continue;
            }
            ModelPricing pricing = new ModelPricing();
            pricing.setProvider(m[0]);
            pricing.setModel(m[1]);
            pricing.setInputPricePer1k(new BigDecimal(m[2]));
            pricing.setOutputPricePer1k(new BigDecimal(m[3]));
            pricing.setCurrency("USD");
            pricing.setStatus(1);
            modelPricingService.save(pricing);
        }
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
