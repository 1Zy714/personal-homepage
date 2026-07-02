package com.personal.dto.ai;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.util.List;

@Data
public class AiChatRequest {
    @NotBlank(message = "消息不能为空")
    private String message;

    private List<ChatMessage> history;
}
