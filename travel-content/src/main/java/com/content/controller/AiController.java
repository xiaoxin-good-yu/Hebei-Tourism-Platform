package com.content.controller;

import com.common.domain.R;
import com.content.ai.rag.RagService;
import com.content.service.AiService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.Objects;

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
    public R<String> imageRecognition(
            @RequestPart("file") MultipartFile file,
            @RequestParam(value = "message", required = false) String message) {
        return R.ok(aiService.imageRecognition(file, message));
    }
    
    @Operation(summary = "刷新知识库(RAG)")
    @PostMapping("/rag/refresh")
    public R<Void> refreshKnowledgeBase() {
        ragService.refreshKnowledgeBase();
        return R.ok(null);
    }

    @Operation(summary = "上传外部知识库文档")
    @PostMapping(value = "/rag/upload", consumes = "multipart/form-data")
    public R<Void> uploadKnowledgeFile(@RequestPart("file") MultipartFile file) throws IOException {
        // 1. 将 MultipartFile 保存到本地临时目录
        String originalFilename = file.getOriginalFilename();
        File tempFile = File.createTempFile("knowledge-", "-" + originalFilename);
        file.transferTo(tempFile);

        // 2. 判断文件类型并调用对应的导入方法，传入原始文件名作为唯一标识的依据
        if (Objects.requireNonNull(originalFilename).endsWith(".pdf")) {
            ragService.importExternalPdfFile(tempFile.getAbsolutePath(), originalFilename);
        } else {
            ragService.importExternalTextFile(tempFile.getAbsolutePath(), originalFilename);
        }

        // 3. 删除临时文件
        if (!tempFile.delete()) {
            // 这里可以只是打印日志，不抛出异常，以免影响主流程返回成功
            // 也可以使用 tempFile.deleteOnExit() 作为后备手段
            tempFile.deleteOnExit();
        }

        return R.ok(null);
    }
}
