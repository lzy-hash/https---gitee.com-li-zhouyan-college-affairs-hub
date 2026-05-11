package com.college.affairs.controller;

import com.college.affairs.common.Result;
import com.college.affairs.security.LoginUser;
import com.college.affairs.service.WorkOrderService;
import com.college.affairs.vo.DashboardVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 首页仪表盘控制器
 */
@Slf4j
@RestController
@RequestMapping("/dashboard")
@Tag(name = "首页仪表盘", description = "获取首页仪表盘数据")
public class DashboardController {

    private final WorkOrderService workOrderService;

    public DashboardController(WorkOrderService workOrderService) {
        this.workOrderService = workOrderService;
    }

    @GetMapping("/data")
    @Operation(summary = "获取仪表盘数据", description = "根据用户角色返回不同的仪表盘数据")
    public Result<DashboardVO> getDashboardData(@AuthenticationPrincipal LoginUser loginUser) {
        DashboardVO dashboard = workOrderService.getDashboardData(loginUser.getId(), loginUser.getRoleCode());
        return Result.success(dashboard);
    }
}
