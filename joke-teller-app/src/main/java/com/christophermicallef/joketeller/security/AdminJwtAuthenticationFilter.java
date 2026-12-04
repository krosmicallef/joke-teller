package com.christophermicallef.joketeller.security;

import com.christophermicallef.joketeller.services.service.AdminUserService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class AdminJwtAuthenticationFilter extends OncePerRequestFilter {
    public static final String AUTHENTICATED_USERNAME = AdminJwtAuthenticationFilter.class.getName() + ".username";
    public static final String AUTHENTICATED_USER_ID = AdminJwtAuthenticationFilter.class.getName() + ".userId";
    private final JwtTokenService tokens;
    private final AdminUserService users;

    public AdminJwtAuthenticationFilter(JwtTokenService tokens, AdminUserService users) {
        this.tokens = tokens;
        this.users = users;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        String authorization = request.getHeader("Authorization");
        if (authorization != null && authorization.startsWith("Bearer ")) {
            tokens.getClaims(authorization.substring(7).trim()).ifPresent(claims ->
                    users.findActiveTokenUser(claims.userId(), claims.tokenVersion()).ifPresent(user -> {
                        request.setAttribute(AUTHENTICATED_USERNAME, user.getUsername());
                        request.setAttribute(AUTHENTICATED_USER_ID, user.getId());
                        var authentication = new UsernamePasswordAuthenticationToken(user.getUsername(), null,
                                AuthorityUtils.createAuthorityList("ROLE_ADMIN"));
                        SecurityContextHolder.getContext().setAuthentication(authentication);
                    }));
        }
        chain.doFilter(request, response);
    }

}
