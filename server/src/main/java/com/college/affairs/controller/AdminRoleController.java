package com.college.affairs.controller;

import com.college.affairs.common.Result;
import com.college.affairs.entity.SysRole;
import com.college.affairs.service.SysRoleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 管理-角色控制器
 */
@Slf4j
@RestController
@RequestMapping("/admin/role")
@Tag(name = "管理-角色管理", description = "角色CRUD管理")
public class AdminRoleController {

    private final SysRoleService roleService;

    public AdminRoleController(SysRoleService roleService) {
        this.roleService = roleService;
    }

    @GetMapping("/list")
    @Operation(summary = "角色列表", description = "获取所有角色列表")
    public Result<List<SysRole>> getRoleList() {
        return Result.success(roleService.listEnabled());
    }

    @GetMapping("/{id}")
    @Operation(summary = "角色详情", description = "获取角色详细信息")
    public Result<SysRole> getRoleDetail(@PathVariable Long id) {
        SysRole role = roleService.getById(id);
        return Result.success(role);
    }

    @PostMapping("/create")
    @Operation(summary = "创建角色", description = "创建新角色")
    public Result<Void> createRole(@RequestBody SysRole role) {
        roleService.createRole(role);
        return Result.success("角色创建成功");
    }

    @PutMapping("/update")
    @Operation(summary = "更新角色", description = "更新角色信息")
    public Result<Void> updateRole(@RequestBody SysRole role) {
        roleService.updateRole(role);
        return Result.success("角色更新成功");
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除角色", description = "删除角色")
    public Result<Void> deleteRole(@PathVariable Long id) {
        roleService.deleteRole(id);
        return Result.success("角色删除成功");
    }

    @PutMapping("/permissions/{id}")
    @Operation(summary = "配置权限", description = "配置角色的权限标识")
    public Result<Void> updatePermissions(
            @PathVariable Long id,
            @RequestBody List<String> permissions) {
        roleService.updatePermissions(id, permissions);
        return Result.success("权限配置成功");
    }
}
