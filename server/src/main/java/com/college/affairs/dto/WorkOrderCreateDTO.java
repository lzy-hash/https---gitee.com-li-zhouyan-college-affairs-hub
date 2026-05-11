package com.college.affairs.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

/**
 * 工单创建DTO
 */
@Data
@Schema(description = "工单创建请求")
public class WorkOrderCreateDTO {

    @Schema(description = "工单标题", required = true, example = "教室投影仪故障")
    @NotBlank(message = "工单标题不能为空")
    private String title;

    @Schema(description = "工单内容", required = true)
    @NotBlank(message = "工单内容不能为空")
    private String content;

    @Schema(description = "表单类型ID", required = true)
    @NotNull(message = "表单类型不能为空")
    private Long formTypeId;

    @Schema(description = "优先级(1低 2中 3高)", example = "2")
    private Integer priority;

    @Schema(description = "附件URL列表")
    private List<String> attachments;

    @Schema(description = "截止时间")
    private String deadline;
}
