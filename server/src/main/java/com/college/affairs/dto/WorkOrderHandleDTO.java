package com.college.affairs.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 工单处理DTO
 */
@Data
@Schema(description = "工单处理请求")
public class WorkOrderHandleDTO {

    @Schema(description = "工单ID", required = true)
    private Long workOrderId;

    @Schema(description = "处理内容/说明")
    private String content;

    @Schema(description = "附件URL列表")
    private java.util.List<String> attachments;
}
