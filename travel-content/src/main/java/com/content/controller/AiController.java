package com.content.controller;

import com.common.domain.R;
import com.content.service.AiService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import com.content.ai.rag.RagService;

@Tag(name = "AI助手接口")
@RestController
@RequestMapping("/travel/ai")
@RequiredArgsConstructor
public class AiController {

    private final AiService aiService;
    private final RagService ragService;

    @Operation(summary = "AI对话")
    @PostMapping("/chat")
    public R<String> chat(@RequestParam String message, @RequestParam(required = false) String conversationId) {
        return R.ok(aiService.chat(message, conversationId));
    }

    @Operation(summary = "图片识别")
    @PostMapping(value = "/image", consumes = "multipart/form-data")
    public R<String> imageRecognition(@RequestPart("file") MultipartFile file) {
        return R.ok(aiService.imageRecognition(file));
    }
    
    @Operation(summary = "刷新知识库(RAG)")
    @PostMapping("/rag/refresh")
    public R<Void> refreshKnowledgeBase() {
        ragService.refreshKnowledgeBase();
        return R.ok(null);
    }
}
