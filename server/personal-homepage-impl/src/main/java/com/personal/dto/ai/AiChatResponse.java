package com.personal.dto.ai;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AiChatResponse {
    /** 会话 ID（服务端记忆用） */
    private String conversationId;

    /** AI 回复内容 */
    private String reply;

    /** 当前会话的历史消息 */
    private List<ChatMessage> history;
}
