package com.college.affairs.controller;

import com.college.affairs.common.Result;
import com.college.affairs.entity.WorkOrder;
import com.college.affairs.security.LoginUser;
import com.college.affairs.service.WorkOrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 工单处理控制器
 */
@Slf4j
@RestController
@RequestMapping("/handle")
@Tag(name = "工单处理", description = "工单受理、处理、完成、转交等")
public class HandleController {

    private final WorkOrderService workOrderService;

    public HandleController(WorkOrderService workOrderService) {
        this.workOrderService = workOrderService;
    }

    @GetMapping("/pending")
    @Operation(summary = "待办工单", description = "获取当前处理人的待办工单列表")
    public Result<?> getPendingOrders(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @AuthenticationPrincipal LoginUser loginUser) {
        return Result.success(workOrderService.listPendingOrders(loginUser.getId(), pageNum, pageSize));
    }

    @GetMapping("/handled")
    @Operation(summary = "已办工单", description = "获取当前处理人的已办工单列表")
    public Result<?> getHandledOrders(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @AuthenticationPrincipal LoginUser loginUser) {
        return Result.success(workOrderService.listHandledOrders(loginUser.getId(), pageNum, pageSize));
    }

    @PutMapping("/accept")
    @Operation(summary = "受理工单", description = "处理人受理待处理的工单")
    public Result<Void> acceptOrder(
            @RequestBody Map<String, Object> params,
            @AuthenticationPrincipal LoginUser loginUser) {
        Long orderId = Long.valueOf(params.get("workOrderId").toString());
        workOrderService.acceptOrder(orderId, loginUser.getId());
        return Result.success("工单已受理");
    }

    @PutMapping("/reject")
    @Operation(summary = "拒绝工单", description = "处理人拒绝工单")
    public Result<Void> rejectOrder(
            @RequestBody Map<String, Object> params,
            @AuthenticationPrincipal LoginUser loginUser) {
        Long orderId = Long.valueOf(params.get("workOrderId").toString());
        String reason = params.getOrDefault("reason", "").toString();
        workOrderService.rejectOrder(orderId, reason, loginUser.getId());
        return Result.success("工单已退回");
    }

    @PutMapping("/process")
    @Operation(summary = "处理工单", description = "处理人完成工单处理，提交给用户确认")
    public Result<Void> processOrder(
            @RequestBody Map<String, Object> params,
            @AuthenticationPrincipal LoginUser loginUser) {
        Long orderId = Long.valueOf(params.get("workOrderId").toString());
        String content = params.getOrDefault("content", "").toString();
        workOrderService.processOrder(orderId, content, loginUser.getId());
        return Result.success("处理完成，等待用户确认");
    }

    @PutMapping("/complete")
    @Operation(summary = "完成工单", description = "处理人强制完成工单")
    public Result<Void> completeOrder(
            @RequestBody Map<String, Object> params,
            @AuthenticationPrincipal LoginUser loginUser) {
        Long orderId = Long.valueOf(params.get("workOrderId").toString());
        workOrderService.completeOrder(orderId, loginUser.getId());
        return Result.success("工单已完成");
    }

    @PutMapping("/transfer")
    @Operation(summary = "转交工单", description = "处理人将工单转交给其他人")
    public Result<Void> transferOrder(
            @RequestBody Map<String, Object> params,
            @AuthenticationPrincipal LoginUser loginUser) {
        Long orderId = Long.valueOf(params.get("workOrderId").toString());
        Long toHandlerId = Long.valueOf(params.get("toHandlerId").toString());
        String reason = params.getOrDefault("reason", "").toString();
        workOrderService.transferOrder(orderId, toHandlerId, reason, loginUser.getId());
        return Result.success("工单已转交");
    }
}
