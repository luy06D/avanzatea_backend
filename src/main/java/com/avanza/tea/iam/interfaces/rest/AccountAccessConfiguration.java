package com.avanza.tea.iam.interfaces.rest;

import com.avanza.tea.iam.application.AccountService;
import com.avanza.tea.iam.application.dto.UserResponseDto;
import com.avanza.tea.iam.domain.model.enums.RolUser;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.util.Optional;

@Configuration
public class AccountAccessConfiguration implements WebMvcConfigurer {
    private final AccountService accounts;

    public AccountAccessConfiguration(AccountService accounts) {
        this.accounts = accounts;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(access(true))
                .addPathPatterns("/api/users/**", "/api/persons/**", "/api/patients/**", "/api/specialists/**", "/api/routines/**", "/api/activities/**",
                        "/api/pictograms/**", "/api/goals/**", "/api/tracking/**");
        registry.addInterceptor(access(false))
                .addPathPatterns("/api/auth/profile", "/api/auth/password");
    }

    private HandlerInterceptor access(boolean adminRequired) {
        return new HandlerInterceptor() {
            @Override
            public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
                HttpSession session = request.getSession(false);
                if (session == null || !(session.getAttribute(AuthController.USER_ID) instanceof Long userId)) {
                    response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                    return false;
                }

                Optional<UserResponseDto> user = accounts.activeAccount(userId);
                if (user.isEmpty()) {
                    session.invalidate();
                    response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                    return false;
                }
                if (adminRequired && !RolUser.ADMIN.name().equals(user.get().role())) {
                    response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                    return false;
                }
                return true;
            }
        };
    }
}
