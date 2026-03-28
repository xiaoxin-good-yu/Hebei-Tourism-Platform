package com.admin.client;

import com.common.domain.R;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.multipart.MultipartFile;

@FeignClient(name = "travel-content-service")
public interface AiClient {

    @PostMapping("/travel/ai/rag/refresh")
    R<Void> refreshKnowledgeBase();

    @PostMapping(value = "/travel/ai/rag/upload", consumes = "multipart/form-data")
    R<Void> uploadKnowledgeFile(@RequestPart("file") MultipartFile file);
}
