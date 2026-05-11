package com.college.affairs.security;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.college.affairs.common.Constants;
import com.college.affairs.entity.SysRole;
import com.college.affairs.entity.SysUser;
import com.college.affairs.mapper.SysRoleMapper;
import com.college.affairs.service.SysUserService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Lazy;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Collections;
import java.util.List;

/**
 * JWT认证过滤器
 */
@Slf4j
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtTokenProvider jwtTokenProvider;
    private final SysUserService sysUserService;
    private final SysRoleMapper sysRoleMapper;

    public JwtAuthenticationFilter(JwtTokenProvider jwtTokenProvider, @Lazy SysUserService sysUserService, SysRoleMapper sysRoleMapper) {
        this.jwtTokenProvider = jwtTokenProvider;
        this.sysUserService = sysUserService;
        this.sysRoleMapper = sysRoleMapper;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, 
                                    FilterChain filterChain) throws ServletException, IOException {
        try {
            String jwt = getJwtFromRequest(request);
            
            if (StringUtils.hasText(jwt) && jwtTokenProvider.validateToken(jwt)) {
                Long userId = jwtTokenProvider.getUserIdFromToken(jwt);
                
                SysUser user = sysUserService.getById(userId);
                if (user != null && user.getStatus() == 1) {
                    // 获取用户角色
                    String roleCode = null;
                    if (user.getRoleId() != null) {
                        SysRole role = sysRoleMapper.selectById(user.getRoleId());
                        if (role != null) {
                            roleCode = role.getCode();
                        }
                    }
                    
                    // 获取用户权限
                    List<SimpleGrantedAuthority> authorities = Collections.singletonList(
                        new SimpleGrantedAuthority("ROLE_" + (roleCode != null ? roleCode : "USER"))
                    );
                    
                    // 创建认证对象
                    LoginUser loginUser = new LoginUser(user, roleCode);
                    UsernamePasswordAuthenticationToken authentication = 
                        new UsernamePasswordAuthenticationToken(loginUser, null, authorities);
                    authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                    
                    // 设置到安全上下文
                    SecurityContextHolder.getContext().setAuthentication(authentication);
                }
            }
        } catch (Exception e) {
            log.error("JWT认证失败: {}", e.getMessage());
        }
        
        filterChain.doFilter(request, response);
    }

    private String getJwtFromRequest(HttpServletRequest request) {
        String bearerToken = request.getHeader(Constants.JWT.TOKEN_HEADER);
        if (StringUtils.hasText(bearerToken) && bearerToken.startsWith(Constants.JWT.TOKEN_PREFIX)) {
            return bearerToken.substring(Constants.JWT.TOKEN_PREFIX.length());
        }
        return null;
    }
}
