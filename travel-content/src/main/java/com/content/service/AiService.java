package com.content.service;

import org.springframework.web.multipart.MultipartFile;

public interface AiService {
    
    /**
     * 普通纯文本对话
     */
    String chat(String message, String conversationId);

    /**
     * 多模态图像识别对话 (图片 + 可选文字)
     */
    String imageRecognition(MultipartFile file, String message);
}
