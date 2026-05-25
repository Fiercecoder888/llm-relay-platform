package com.zhaohb.llmrelayserver.model.dto;

import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
public class RelayChatRequest {
    private String model;
    @NotEmpty
    private List<Map<String, Object>> messages;
    private Double temperature;
}
