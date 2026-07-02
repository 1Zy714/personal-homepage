package com.personal.controller;

import com.personal.common.Result;
import com.personal.dto.ai.AiChatRequest;
import com.personal.dto.ai.AiChatResponse;
import com.personal.service.impl.AiChatServiceImpl;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/ai")
public class AiController {

    private static final Logger log = LoggerFactory.getLogger(AiController.class);

    private final AiChatServiceImpl aiChatService;

    public AiController(AiChatServiceImpl aiChatService) {
        this.aiChatService = aiChatService;
    }

    @PostMapping("/chat")
    public Result<AiChatResponse> chat(@Valid @RequestBody AiChatRequest request) {
        log.info("AI 查询请求: conversationId={}, message={}, historySize={}",
                request.getConversationId(),
                truncate(request.getMessage(), 50),
                request.getHistory() != null ? request.getHistory().size() : 0);

        AiChatResponse response = aiChatService.chat(request);
        return Result.success(response);
    }

    @GetMapping("/health")
    public Result<String> health() {
        return Result.success("AI 服务正常");
    }

    private String truncate(String s, int maxLen) {
        if (s == null) return null;
        return s.length() <= maxLen ? s : s.substring(0, maxLen) + "...";
    }
}
