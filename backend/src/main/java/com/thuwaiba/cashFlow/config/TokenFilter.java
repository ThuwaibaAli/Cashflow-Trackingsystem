package com.thuwaiba.cashFlow.config;

import com.thuwaiba.cashFlow.model.TokenData;
import com.thuwaiba.cashFlow.other.ApiResponse;
import com.thuwaiba.cashFlow.other.TimeUtil;
import com.thuwaiba.cashFlow.other.UserStatus;
import com.thuwaiba.cashFlow.repository.TokenDataRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.util.Collections;

@Component
public class TokenFilter extends OncePerRequestFilter {
    @Autowired
    private TokenDataRepository tokenRepository;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            filterChain.doFilter(request, response);
            return;
        }
        String path = request.getRequestURI();
        if (path.contains("/api/attachment/save") || path.contains("/api/users/login") ||
                path.contains("/api/users/register")) {
            filterChain.doFilter(request, response);
            return;
        }
        String token = request.getHeader("Y-Token");
        String userIdStr = request.getHeader("X-User-Id");

        if (token != null && userIdStr != null) {
            try {
                Long userId = Long.parseLong(userIdStr);
                TokenData tokenData = tokenRepository.findByTokenAndUsersId(token, userId).orElse(null);
                if (tokenData != null && tokenData.getUsers() != null
                        && !tokenData.getUsers().getStatus().equals(UserStatus.block)
                        && (tokenData.getUsers().getFailedTime() == null || tokenData.getUsers().getFailedTime().isBefore(TimeUtil.now()))
                ) {
                    SimpleGrantedAuthority authority = new SimpleGrantedAuthority("ROLE_" + tokenData.getUsers().getRole().name());
                    UsernamePasswordAuthenticationToken authentication =
                            new UsernamePasswordAuthenticationToken(userId, null, Collections.singletonList(authority));
                    SecurityContextHolder.getContext().setAuthentication(authentication);
                    filterChain.doFilter(request, response);
                    return;
                }
            } catch (Exception e) {
                System.err.println("Token validation error: " + e.getMessage());
            }
        }
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        ApiResponse apiResponse = new ApiResponse(false, "Session expired or unauthorized!", true);
        ObjectMapper mapper = new ObjectMapper();
        String jsonResponse = mapper.writeValueAsString(apiResponse);
        response.getWriter().write(jsonResponse);
    }
}
