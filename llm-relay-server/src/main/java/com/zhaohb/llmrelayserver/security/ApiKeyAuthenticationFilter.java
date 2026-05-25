package com.zhaohb.llmrelayserver.security;

import com.zhaohb.llmrelayserver.model.entity.ApiKey;
import com.zhaohb.llmrelayserver.service.ApiKeyService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

@Component
@RequiredArgsConstructor
public class ApiKeyAuthenticationFilter extends OncePerRequestFilter {
    private final ApiKeyService apiKeyService;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        try {
            if (request.getRequestURI().startsWith("/api/relay/")) {
                String apiKey = request.getHeader("X-API-Key");
                if (StringUtils.hasText(apiKey)) {
                    ApiKey keyEntity = apiKeyService.verifyRawKey(apiKey);
                    if (keyEntity != null) {
                        ApiCallerContextHolder.set(new ApiCallerContext(keyEntity.getUserId(), keyEntity.getId(), "API_KEY"));
                        var auth = new UsernamePasswordAuthenticationToken(
                                "api-key-user-" + keyEntity.getUserId(), null, List.of()
                        );
                        SecurityContextHolder.getContext().setAuthentication(auth);
                    }
                }
            }
            filterChain.doFilter(request, response);
        } finally {
            ApiCallerContextHolder.clear();
        }
    }
}

