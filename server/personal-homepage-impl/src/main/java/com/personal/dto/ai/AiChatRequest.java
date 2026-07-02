package com.personal.dto.ai;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.util.List;

@Data
public class AiChatRequest {
    /** 会话 ID（为空则服务端自动创建新会话） */
    private String conversationId;

    @NotBlank(message = "消息不能为空")
    private String message;

    /** 前端携带的历史（兼容旧版，服务端记忆启用后可为空） */
    private List<ChatMessage> history;
}
