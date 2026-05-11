package com.college.affairs.entity;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 评价实体
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("review")
@Schema(description = "评价实体")
public class Review implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "评价ID")
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @Schema(description = "工单ID")
    private Long workOrderId;

    @Schema(description = "评价人ID")
    private Long reviewerId;

    @Schema(description = "评分(1-5)")
    private Integer score;

    @Schema(description = "评价内容")
    private String content;

    @Schema(description = "是否匿名")
    private Integer isAnonymous;

    @Schema(description = "创建时间")
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableLogic
    private Integer deleted;
}
