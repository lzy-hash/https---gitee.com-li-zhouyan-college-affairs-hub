package com.college.affairs.entity;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 处理记录实体
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("handle_record")
@Schema(description = "处理记录实体")
public class HandleRecord implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "记录ID")
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @Schema(description = "工单ID")
    private Long workOrderId;

    @Schema(description = "操作人ID")
    private Long operatorId;

    @Schema(description = "操作人姓名")
    private String operatorName;

    @Schema(description = "操作人部门")
    private String operatorDepartment;

    @Schema(description = "操作类型(accept/reject/process/complete/cancel/transfer)")
    private String action;

    @Schema(description = "处理说明")
    private String content;

    @Schema(description = "附件(JSON数组)")
    private String attachments;

    @Schema(description = "转交人ID(Transfer时)")
    private Long fromHandlerId;

    @Schema(description = "接收人ID(Transfer时)")
    private Long toHandlerId;

    @Schema(description = "创建时间")
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableLogic
    private Integer deleted;
}
