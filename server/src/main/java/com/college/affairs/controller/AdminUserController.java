package com.college.affairs.controller;

import com.college.affairs.common.PageResult;
import com.college.affairs.common.Result;
import com.college.affairs.entity.SysUser;
import com.college.affairs.service.SysUserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 管理-用户控制器
 */
@Slf4j
@RestController
@RequestMapping("/admin/user")
@Tag(name = "管理-用户管理", description = "用户CRUD管理")
public class AdminUserController {

    private final SysUserService sysUserService;

    public AdminUserController(SysUserService sysUserService) {
        this.sysUserService = sysUserService;
    }

    @GetMapping("/list")
    @Operation(summary = "用户列表", description = "分页查询用户列表")
    public Result<PageResult<SysUser>> getUserList(
            @Parameter(description = "关键词") @RequestParam(required = false) String keyword,
            @Parameter(description = "角色ID") @RequestParam(required = false) Long roleId,
            @Parameter(description = "部门ID") @RequestParam(required = false) Long departmentId,
            @Parameter(description = "状态") @RequestParam(required = false) Integer status,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        return Result.success(sysUserService.pageUser(keyword, roleId, departmentId, status, pageNum, pageSize));
    }

    @GetMapping("/{id}")
    @Operation(summary = "用户详情", description = "获取用户详细信息")
    public Result<SysUser> getUserDetail(@PathVariable Long id) {
        SysUser user = sysUserService.getById(id);
        return Result.success(user);
    }

    @GetMapping("/all")
    @Operation(summary = "所有用户", description = "获取所有用户列表（用于下拉选择）")
    public Result<List<SysUser>> getAllUsers(
            @Parameter(description = "角色ID") @RequestParam(required = false) Long roleId) {
        List<SysUser> list = sysUserService.lambdaQuery()
                .eq(roleId != null, SysUser::getRoleId, roleId)
                .list();
        return Result.success(list);
    }

    @PostMapping("/create")
    @Operation(summary = "创建用户", description = "创建新用户")
    public Result<Void> createUser(@RequestBody SysUser user) {
        sysUserService.createUser(user);
        return Result.success("用户创建成功");
    }

    @PutMapping("/update")
    @Operation(summary = "更新用户", description = "更新用户信息")
    public Result<Void> updateUser(@RequestBody SysUser user) {
        sysUserService.updateUser(user);
        return Result.success("用户更新成功");
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除用户", description = "删除用户")
    public Result<Void> deleteUser(@PathVariable Long id) {
        sysUserService.deleteUser(id);
        return Result.success("用户删除成功");
    }

    @PutMapping("/reset-password/{id}")
    @Operation(summary = "重置密码", description = "重置用户密码为123456")
    public Result<Void> resetPassword(@PathVariable Long id) {
        sysUserService.resetPassword(id);
        return Result.success("密码已重置为123456");
    }

    @PutMapping("/toggle-status/{id}")
    @Operation(summary = "切换状态", description = "启用/禁用用户")
    public Result<Void> toggleStatus(
            @PathVariable Long id,
            @RequestParam Integer status) {
        sysUserService.toggleStatus(id, status);
        return Result.success("状态更新成功");
    }
}
