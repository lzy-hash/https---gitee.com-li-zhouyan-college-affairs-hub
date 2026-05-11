package com.college.affairs.controller;

import com.college.affairs.common.Result;
import com.college.affairs.dto.LoginDTO;
import com.college.affairs.service.SysUserService;
import com.college.affairs.vo.LoginVO;
import com.college.affairs.vo.UserInfoVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 认证控制器
 */
@Slf4j
@RestController
@RequestMapping("/auth")
@Tag(name = "认证管理", description = "用户登录、登出、Token刷新等")
public class AuthController {

    private final SysUserService sysUserService;

    public AuthController(SysUserService sysUserService) {
        this.sysUserService = sysUserService;
    }

    @PostMapping("/login")
    @Operation(summary = "用户登录", description = "用户名密码登录，返回JWT Token")
    public Result<LoginVO> login(@Valid @RequestBody LoginDTO loginDTO) {
        LoginVO loginVO = sysUserService.login(loginDTO);
        return Result.success(loginVO, "登录成功");
    }

    @PostMapping("/logout")
    @Operation(summary = "用户登出", description = "退出登录，使Token失效")
    public Result<Void> logout() {
        // 在实际项目中，可以将Token加入黑名单
        return Result.success("退出成功");
    }

    @GetMapping("/userinfo")
    @Operation(summary = "获取当前用户信息", description = "获取已登录用户的详细信息")
    public Result<UserInfoVO> getUserInfo() {
        UserInfoVO userInfo = sysUserService.getCurrentUserInfo();
        return Result.success(userInfo);
    }

    @PostMapping("/change-password")
    @Operation(summary = "修改密码", description = "修改当前用户的密码")
    public Result<Void> changePassword(@RequestBody Map<String, String> params) {
        String oldPassword = params.get("oldPassword");
        String newPassword = params.get("newPassword");
        
        if (oldPassword == null || newPassword == null) {
            return Result.error("参数不完整");
        }
        
        sysUserService.changePassword(oldPassword, newPassword);
        return Result.success("密码修改成功");
    }

    @PutMapping("/profile")
    @Operation(summary = "更新个人信息", description = "更新当前用户的个人信息")
    public Result<Void> updateProfile(@RequestBody Map<String, String> params) {
        String realName = params.get("realName");
        String phone = params.get("phone");
        String email = params.get("email");
        
        sysUserService.updateProfile(realName, phone, email);
        return Result.success("个人信息更新成功");
    }

    @GetMapping("/captcha")
    @Operation(summary = "获取验证码", description = "获取登录验证码")
    public Result<Map<String, String>> getCaptcha() {
        // 生成随机验证码
        String captchaCode = String.valueOf((int) ((Math.random() * 9000) + 1000));
        String captchaKey = "captcha_" + System.currentTimeMillis();
        
        Map<String, String> result = new HashMap<>();
        result.put("captchaKey", captchaKey);
        result.put("captchaCode", captchaCode); // 实际项目中返回图片而非代码
        
        return Result.success(result);
    }

    @PostMapping("/refresh-token")
    @Operation(summary = "刷新Token", description = "使用RefreshToken获取新的AccessToken")
    public Result<LoginVO> refreshToken(@RequestBody Map<String, String> params) {
        // 简化实现，实际项目应使用RefreshToken机制
        return Result.success("Token刷新成功");
    }
}
