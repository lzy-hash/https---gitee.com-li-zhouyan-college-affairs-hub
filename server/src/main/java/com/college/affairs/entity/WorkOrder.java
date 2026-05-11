package com.college.affairs.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 工单实体
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("work_order")
@Schema(description = "工单实体")
public class WorkOrder implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "工单ID")
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @Schema(description = "工单编号")
    private String orderNo;

    @Schema(description = "工单标题")
    private String title;

    @Schema(description = "工单内容")
    private String content;

    @Schema(description = "表单类型ID")
    private Long formTypeId;

    @Schema(description = "创建人ID")
    private Long creatorId;

    @Schema(description = "创建人姓名")
    private String creatorName;

    @Schema(description = "创建人部门")
    private String creatorDepartment;

    @Schema(description = "当前处理人ID")
    private Long currentHandlerId;

    @Schema(description = "当前处理人姓名")
    private String currentHandlerName;

    @Schema(description = "当前处理人部门")
    private String currentHandlerDepartment;

    @Schema(description = "状态(1待受理 2处理中 3待确认 4已完成 5已取消)")
    private Integer status;

    @Schema(description = "优先级(1低 2中 3高)")
    private Integer priority;

    @Schema(description = "附件(JSON数组)")
    private String attachments;

    @Schema(description = "截止时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime deadline;

    @Schema(description = "开始时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime startTime;

    @Schema(description = "完成时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime finishTime;

    @Schema(description = "评分(1-5)")
    private Integer score;

    @Schema(description = "创建时间")
    @TableField(fill = FieldFill.INSERT)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    @TableField(fill = FieldFill.INSERT_UPDATE)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime updateTime;

    @TableLogic
    private Integer deleted;

    /**
     * 关联表单类型
     */
    @TableField(exist = false)
    private FormType formType;

    /**
     * 关联处理记录
     */
    @TableField(exist = false)
    private java.util.List<HandleRecord> handleRecords;

    // ==================== 前端展示字段（非数据库字段） ====================

    /**
     * 表单类型名称
     */
    @TableField(exist = false)
    private String formTypeName;

    /**
     * 紧急程度(与priority相同，用于兼容前端)
     */
    @TableField(exist = false)
    private Integer urgency;

    /**
     * 紧急程度名称
     */
    @TableField(exist = false)
    private String urgencyName;

    /**
     * 状态名称
     */
    @TableField(exist = false)
    private String statusName;

    /**
     * 处理部门名称
     */
    @TableField(exist = false)
    private String handlerDeptName;

    /**
     * 评价内容
     */
    @TableField(exist = false)
    private String evaluation;

    /**
     * 评价时间
     */
    @TableField(exist = false)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime evaluationTime;
}
