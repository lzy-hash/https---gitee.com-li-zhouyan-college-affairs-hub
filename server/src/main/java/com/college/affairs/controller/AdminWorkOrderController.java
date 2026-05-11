package com.college.affairs.controller;

import com.college.affairs.common.PageResult;
import com.college.affairs.common.Result;
import com.college.affairs.entity.WorkOrder;
import com.college.affairs.service.WorkOrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 管理-工单控制器
 */
@Slf4j
@RestController
@RequestMapping("/admin/work-order")
@Tag(name = "管理-工单管理", description = "工单管理（管理员视角）")
public class AdminWorkOrderController {

    private final WorkOrderService workOrderService;

    public AdminWorkOrderController(WorkOrderService workOrderService) {
        this.workOrderService = workOrderService;
    }

    @GetMapping("/list")
    @Operation(summary = "工单列表", description = "管理员获取所有工单列表")
    public Result<PageResult<WorkOrder>> getOrderList(
            @Parameter(description = "关键词") @RequestParam(required = false) String keyword,
            @Parameter(description = "表单类型ID") @RequestParam(required = false) Long formTypeId,
            @Parameter(description = "状态") @RequestParam(required = false) Integer status,
            @Parameter(description = "优先级") @RequestParam(required = false) Integer priority,
            @Parameter(description = "部门ID") @RequestParam(required = false) Long departmentId,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        // 管理员查看所有工单
        return Result.success(workOrderService.listAllOrders(keyword, formTypeId, status, priority, departmentId, pageNum, pageSize));
    }

    @GetMapping("/{id}")
    @Operation(summary = "工单详情", description = "管理员获取工单详细信息")
    public Result<WorkOrder> getOrderDetail(@PathVariable Long id) {
        return Result.success(workOrderService.getOrderDetail(id));
    }

    @GetMapping("/statistics")
    @Operation(summary = "工单统计", description = "获取工单统计数据")
    public Result<Map<String, Object>> getStatistics(
            @Parameter(description = "部门ID") @RequestParam(required = false) Long departmentId,
            @Parameter(description = "开始日期") @RequestParam(required = false) String startDate,
            @Parameter(description = "结束日期") @RequestParam(required = false) String endDate) {
        return Result.success(workOrderService.getStatistics(departmentId, startDate, endDate));
    }

    @GetMapping("/export")
    @Operation(summary = "导出工单", description = "导出工单到Excel")
    public Result<List<WorkOrder>> exportOrders(
            @Parameter(description = "部门ID") @RequestParam(required = false) Long departmentId,
            @Parameter(description = "开始日期") @RequestParam(required = false) String startDate,
            @Parameter(description = "结束日期") @RequestParam(required = false) String endDate) {
        return Result.success(workOrderService.exportOrders(departmentId, startDate, endDate));
    }

    @GetMapping("/reviews")
    @Operation(summary = "评价列表", description = "获取所有工单评价")
    public Result<PageResult<WorkOrder>> getReviews(
            @Parameter(description = "评分") @RequestParam(required = false) Integer rating,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        return Result.success(workOrderService.listReviews(rating, pageNum, pageSize));
    }
}
