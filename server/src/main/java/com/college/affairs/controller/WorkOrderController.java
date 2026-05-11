package com.college.affairs.controller;

import com.college.affairs.common.PageRequest;
import com.college.affairs.common.Result;
import com.college.affairs.dto.WorkOrderCreateDTO;
import com.college.affairs.entity.WorkOrder;
import com.college.affairs.security.LoginUser;
import com.college.affairs.service.WorkOrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 工单控制器
 */
@Slf4j
@RestController
@RequestMapping("/work-order")
@Tag(name = "工单管理", description = "工单创建、查询、处理等")
public class WorkOrderController {

    private final WorkOrderService workOrderService;

    public WorkOrderController(WorkOrderService workOrderService) {
        this.workOrderService = workOrderService;
    }

    @PostMapping("/create")
    @Operation(summary = "创建工单", description = "用户提交新的工单")
    public Result<WorkOrder> createOrder(
            @Valid @RequestBody WorkOrderCreateDTO dto,
            @AuthenticationPrincipal LoginUser loginUser) {
        WorkOrder order = workOrderService.createOrder(dto, loginUser.getId());
        return Result.success(order, "工单提交成功");
    }

    @GetMapping("/my-list")
    @Operation(summary = "我的工单列表", description = "获取当前用户创建的工单列表")
    public Result<?> getMyOrders(
            @Parameter(description = "关键词") @RequestParam(required = false) String keyword,
            @Parameter(description = "表单类型ID") @RequestParam(required = false) Long formTypeId,
            @Parameter(description = "状态") @RequestParam(required = false) Integer status,
            @Parameter(description = "优先级") @RequestParam(required = false) Integer priority,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @AuthenticationPrincipal LoginUser loginUser) {
        return Result.success(workOrderService.listMyOrders(loginUser.getId(), keyword, formTypeId, status, priority, pageNum, pageSize));
    }

    @GetMapping("/{id}")
    @Operation(summary = "工单详情", description = "获取工单详细信息")
    public Result<WorkOrder> getOrderDetail(@PathVariable Long id) {
        return Result.success(workOrderService.getOrderDetail(id));
    }

    @PutMapping("/cancel")
    @Operation(summary = "取消工单", description = "创建者取消自己的工单")
    public Result<Void> cancelOrder(
            @RequestBody Map<String, Object> params,
            @AuthenticationPrincipal LoginUser loginUser) {
        Long orderId = Long.valueOf(params.get("workOrderId").toString());
        String reason = params.getOrDefault("reason", "").toString();
        workOrderService.cancelOrder(orderId, reason, loginUser.getId());
        return Result.success("工单已取消");
    }

    @PutMapping("/review")
    @Operation(summary = "评价工单", description = "创建者评价已完成的工单")
    public Result<Void> reviewOrder(
            @RequestBody Map<String, Object> params,
            @AuthenticationPrincipal LoginUser loginUser) {
        Long orderId = Long.valueOf(params.get("workOrderId").toString());
        Integer score = Integer.valueOf(params.get("score").toString());
        String content = params.getOrDefault("content", "").toString();
        workOrderService.reviewOrder(orderId, score, content, loginUser.getId());
        return Result.success("评价成功");
    }

    @GetMapping("/statistics")
    @Operation(summary = "工单统计", description = "获取工单统计数据")
    public Result<Map<String, Object>> getStatistics(
            @RequestParam(required = false) Long departmentId,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        return Result.success(workOrderService.getStatistics(departmentId, startDate, endDate));
    }
}
