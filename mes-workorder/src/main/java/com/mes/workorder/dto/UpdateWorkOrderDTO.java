package com.mes.workorder.dto;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class UpdateWorkOrderDTO {
    @Pattern(regexp = "^(CREATED|ISSUED|IN_PRODUCTION|PENDING_QC|COMPLETED|CLOSED)$", message = "工单状态不合法")
    private String status;

    @Pattern(regexp = "^(LOW|MEDIUM|HIGH)$", message = "优先级必须为 LOW/MEDIUM/HIGH")
    private String priority;

    @Size(max = 500, message = "备注长度不能超过500")
    private String remark;

    @Size(max = 100, message = "产品名称长度不能超过100")
    private String productName;

    @Size(max = 100, message = "产品型号长度不能超过100")
    private String productModel;

    private Long productId;
    private Long bomId;

    @Positive(message = "计划数量必须大于0")
    private Integer planQuantity;

    private Long workstationId;
    private Long processTemplateId;
    private LocalDateTime plannedStartTime;
    private LocalDateTime plannedEndTime;
}
