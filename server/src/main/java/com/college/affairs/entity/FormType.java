package com.college.affairs.entity;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 表单类型实体
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("form_type")
@Schema(description = "表单类型实体")
public class FormType implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "类型ID")
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @Schema(description = "类型名称")
    private String name;

    @Schema(description = "类型编码")
    private String code;

    @Schema(description = "图标")
    private String icon;

    @Schema(description = "颜色")
    private String color;

    @Schema(description = "描述")
    private String description;

    @Schema(description = "表单配置(JSON)")
    private String formConfig;

    @Schema(description = "优先级(1低 2中 3高)")
    private Integer priority;

    @Schema(description = "排序号")
    private Integer sort;

    @Schema(description = "预计处理时长(小时)")
    private Integer estimatedHours;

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
