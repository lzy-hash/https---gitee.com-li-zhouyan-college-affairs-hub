package com.college.affairs.controller;

import com.college.affairs.common.Result;
import com.college.affairs.entity.DispatchRule;
import com.college.affairs.entity.FormType;
import com.college.affairs.service.DispatchRuleService;
import com.college.affairs.service.FormTypeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 管理-表单类型控制器
 */
@Slf4j
@RestController
@RequestMapping("/admin/form-type")
@Tag(name = "管理-表单类型管理", description = "表单类型和分发规则管理")
public class AdminFormTypeController {

    private final FormTypeService formTypeService;
    private final DispatchRuleService dispatchRuleService;

    public AdminFormTypeController(FormTypeService formTypeService, 
                                   DispatchRuleService dispatchRuleService) {
        this.formTypeService = formTypeService;
        this.dispatchRuleService = dispatchRuleService;
    }

    // ==================== 表单类型 ====================

    @GetMapping("/list")
    @Operation(summary = "表单类型列表", description = "获取所有表单类型")
    public Result<List<FormType>> getFormTypeList() {
        return Result.success(formTypeService.list());
    }

    @GetMapping("/{id}")
    @Operation(summary = "表单类型详情", description = "获取表单类型详细信息")
    public Result<FormType> getFormTypeDetail(@PathVariable Long id) {
        FormType formType = formTypeService.getById(id);
        return Result.success(formType);
    }

    @PostMapping("/create")
    @Operation(summary = "创建表单类型", description = "创建新表单类型")
    public Result<Void> createFormType(@RequestBody FormType formType) {
        formTypeService.createFormType(formType);
        return Result.success("表单类型创建成功");
    }

    @PutMapping("/update")
    @Operation(summary = "更新表单类型", description = "更新表单类型信息")
    public Result<Void> updateFormType(@RequestBody FormType formType) {
        formTypeService.updateFormType(formType);
        return Result.success("表单类型更新成功");
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除表单类型", description = "删除表单类型")
    public Result<Void> deleteFormType(@PathVariable Long id) {
        formTypeService.deleteFormType(id);
        return Result.success("表单类型删除成功");
    }

    @PutMapping("/toggle-status/{id}")
    @Operation(summary = "切换状态", description = "启用/禁用表单类型")
    public Result<Void> toggleStatus(
            @PathVariable Long id,
            @RequestParam Integer status) {
        FormType formType = formTypeService.getById(id);
        formType.setStatus(status);
        formTypeService.updateById(formType);
        return Result.success("状态更新成功");
    }

    // ==================== 分发规则 ====================

    @GetMapping("/dispatch-rules")
    @Operation(summary = "分发规则列表", description = "获取所有分发规则")
    public Result<List<DispatchRule>> getDispatchRules() {
        return Result.success(dispatchRuleService.list());
    }

    @GetMapping("/dispatch-rules/{formTypeId}")
    @Operation(summary = "表单类型的分发规则", description = "获取指定表单类型的分发规则")
    public Result<List<DispatchRule>> getDispatchRulesByFormType(@PathVariable Long formTypeId) {
        return Result.success(dispatchRuleService.listByFormType(formTypeId));
    }

    @PostMapping("/dispatch-rules/create")
    @Operation(summary = "创建分发规则", description = "创建新的分发规则")
    public Result<Void> createDispatchRule(@RequestBody DispatchRule rule) {
        dispatchRuleService.createRule(rule);
        return Result.success("分发规则创建成功");
    }

    @PutMapping("/dispatch-rules/update")
    @Operation(summary = "更新分发规则", description = "更新分发规则")
    public Result<Void> updateDispatchRule(@RequestBody DispatchRule rule) {
        dispatchRuleService.updateRule(rule);
        return Result.success("分发规则更新成功");
    }

    @DeleteMapping("/dispatch-rules/{id}")
    @Operation(summary = "删除分发规则", description = "删除分发规则")
    public Result<Void> deleteDispatchRule(@PathVariable Long id) {
        dispatchRuleService.deleteRule(id);
        return Result.success("分发规则删除成功");
    }
}
