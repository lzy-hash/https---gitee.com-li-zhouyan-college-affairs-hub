package com.college.affairs.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * 仪表盘数据VO
 */
@Data
@Schema(description = "仪表盘数据")
public class DashboardVO {

    // 管理员数据
    @Schema(description = "统计数据")
    private Statistics statistics;

    // 处理人员数据
    @Schema(description = "我的任务")
    private MyTasks myTasks;

    @Schema(description = "今日完成数")
    private Long todayCompleted;

    @Schema(description = "本周完成数")
    private Long weekCompleted;

    // 普通用户数据
    @Schema(description = "我的工单")
    private MyOrders myOrders;

    // 通用数据
    @Schema(description = "待处理工单列表")
    private List<WorkOrderSimpleVO> pendingOrders;

    @Schema(description = "最新公告")
    private List<AnnouncementSimpleVO> recentAnnouncements;

    @Data
    @Schema(description = "统计数据")
    public static class Statistics {
        @Schema(description = "工单总数")
        private Long total;
        
        @Schema(description = "今日新增")
        private Long today;
        
        @Schema(description = "本周新增")
        private Long week;
        
        @Schema(description = "待处理")
        private Long pending;
        
        @Schema(description = "紧急工单")
        private Long urgent;
        
        @Schema(description = "平均处理时长(小时)")
        private Double avgHandleHours;
    }

    @Data
    @Schema(description = "我的任务")
    public static class MyTasks {
        @Schema(description = "待处理数")
        private Long pending;
        
        @Schema(description = "处理中")
        private Long processing;
        
        @Schema(description = "紧急数")
        private Long urgent;
    }

    @Data
    @Schema(description = "我的工单")
    public static class MyOrders {
        @Schema(description = "总数")
        private Long total;
        
        @Schema(description = "待处理")
        private Long pending;
        
        @Schema(description = "处理中")
        private Long processing;
        
        @Schema(description = "已完成")
        private Long completed;
    }

    @Data
    @Schema(description = "工单简况")
    public static class WorkOrderSimpleVO {
        @Schema(description = "工单ID")
        private Long id;
        
        @Schema(description = "工单编号")
        private String orderNo;
        
        @Schema(description = "标题")
        private String title;
        
        @Schema(description = "状态")
        private Integer status;
        
        @Schema(description = "紧急程度")
        private Integer priority;
        
        @Schema(description = "创建时间")
        private String createTime;
        
        @Schema(description = "创建人ID")
        private Long creatorId;
        
        @Schema(description = "表单类型名称")
        private String formTypeName;
    }

    @Data
    @Schema(description = "公告简况")
    public static class AnnouncementSimpleVO {
        @Schema(description = "公告ID")
        private Long id;
        
        @Schema(description = "标题")
        private String title;
        
        @Schema(description = "发布时间")
        private String publishTime;
    }
}
