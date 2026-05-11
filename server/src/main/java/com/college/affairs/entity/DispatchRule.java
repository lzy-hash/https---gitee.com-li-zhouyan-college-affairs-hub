package com.college.affairs.entity;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 分发规则实体
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("dispatch_rule")
@Schema(description = "分发规则实体")
public class DispatchRule implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "规则ID")
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @Schema(description = "表单类型ID")
    private Long formTypeId;

    @Schema(description = "指定部门ID")
    private Long departmentId;

    @Schema(description = "指定处理人ID")
    private Long handlerId;

    @Schema(description = "优先级")
    private Integer priority;

    @Schema(description = "匹配条件(JSON)")
    private String conditions;

    @Schema(description = "状态(1启用 0禁用)")
    private Integer status;

    @Schema(description = "创建时间")
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableLogic
    private Integer deleted;
}
