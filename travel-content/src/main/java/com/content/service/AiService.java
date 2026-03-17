package com.content.service;

import org.springframework.web.multipart.MultipartFile;

public interface AiService {

    String chat(String message, String conversationId);

    String imageRecognition(MultipartFile file);
}
