package com.college.affairs.controller;

import com.college.affairs.common.Result;
import com.college.affairs.entity.SysDepartment;
import com.college.affairs.service.SysDepartmentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 管理-部门控制器
 */
@Slf4j
@RestController
@RequestMapping("/admin/department")
@Tag(name = "管理-部门管理", description = "部门CRUD管理")
public class AdminDepartmentController {

    private final SysDepartmentService departmentService;

    public AdminDepartmentController(SysDepartmentService departmentService) {
        this.departmentService = departmentService;
    }

    @GetMapping("/tree")
    @Operation(summary = "部门树", description = "获取部门树形结构")
    public Result<List<SysDepartment>> getDepartmentTree() {
        return Result.success(departmentService.getDepartmentTree());
    }

    @GetMapping("/list")
    @Operation(summary = "部门列表", description = "获取所有部门列表")
    public Result<List<SysDepartment>> getDepartmentList(
            @Parameter(description = "父部门ID") @RequestParam(required = false) Long parentId) {
        return Result.success(departmentService.listByParentId(parentId));
    }

    @GetMapping("/{id}")
    @Operation(summary = "部门详情", description = "获取部门详细信息")
    public Result<SysDepartment> getDepartmentDetail(@PathVariable Long id) {
        SysDepartment dept = departmentService.getById(id);
        return Result.success(dept);
    }

    @PostMapping("/create")
    @Operation(summary = "创建部门", description = "创建新部门")
    public Result<Void> createDepartment(@RequestBody SysDepartment department) {
        departmentService.createDepartment(department);
        return Result.success("部门创建成功");
    }

    @PutMapping("/update")
    @Operation(summary = "更新部门", description = "更新部门信息")
    public Result<Void> updateDepartment(@RequestBody SysDepartment department) {
        departmentService.updateDepartment(department);
        return Result.success("部门更新成功");
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除部门", description = "删除部门")
    public Result<Void> deleteDepartment(@PathVariable Long id) {
        departmentService.deleteDepartment(id);
        return Result.success("部门删除成功");
    }
}
