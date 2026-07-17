package com.carrental.security;

import com.carrental.auth.entity.User;
import com.carrental.auth.repository.UserRepository;
import com.carrental.tenant.TenantContext;
import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;
import java.io.IOException;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtTokenProvider tokenProvider;
    private final UserRepository userRepository;

    public JwtAuthenticationFilter(JwtTokenProvider tokenProvider, UserRepository userRepository) {
        this.tokenProvider = tokenProvider;
        this.userRepository = userRepository;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        
        try {
            String jwt = getJwtFromRequest(request);

            if (StringUtils.hasText(jwt) && tokenProvider.validateToken(jwt)) {
                Claims claims = tokenProvider.getClaims(jwt);
                String email = claims.getSubject();

                // Lock check: check if the user exists and is active
                User user = userRepository.findByEmail(email).orElse(null);
                if (user == null || !user.isActive()) {
                    filterChain.doFilter(request, response);
                    return;
                }

                String role = claims.get("role", String.class);
                String tenantIdStr = claims.get("tenant_id", String.class);
                List<?> branchIdsList = claims.get("branch_ids", List.class);

                // Configure Tenant Context
                if (tenantIdStr != null) {
                    TenantContext.setTenantId(UUID.fromString(tenantIdStr));
                }

                if (branchIdsList != null) {
                    List<UUID> branchIds = branchIdsList.stream()
                            .map(obj -> UUID.fromString(obj.toString()))
                            .collect(Collectors.toList());
                    TenantContext.setBranchIds(branchIds);
                }

                // Map authorities
                List<SimpleGrantedAuthority> authorities = List.of();
                if (role != null) {
                    authorities = List.of(new SimpleGrantedAuthority("ROLE_" + role));
                } else if (claims.get("is_super_admin", Boolean.class) != null && claims.get("is_super_admin", Boolean.class)) {
                    authorities = List.of(new SimpleGrantedAuthority("ROLE_SUPER_ADMIN"));
                }

                UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
                        email, null, authorities);
                authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

                SecurityContextHolder.getContext().setAuthentication(authentication);
            }
            
            filterChain.doFilter(request, response);
            
        } finally {
            // Clean up ThreadLocal contexts to avoid leak/pollution in thread pool
            TenantContext.clear();
        }
    }

    private String getJwtFromRequest(HttpServletRequest request) {
        String bearerToken = request.getHeader("Authorization");
        if (StringUtils.hasText(bearerToken) && bearerToken.startsWith("Bearer ")) {
            return bearerToken.substring(7);
        }
        return null;
    }
}
