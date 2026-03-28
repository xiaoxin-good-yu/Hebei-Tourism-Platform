package com.content.service.impl;

import com.content.ai.rag.RagService;
import com.content.service.AiService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.client.advisor.QuestionAnswerAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.InMemoryChatMemory;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.ai.openai.OpenAiChatOptions;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.InputStreamResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.util.MimeTypeUtils;
import org.springframework.util.StreamUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

@Service
@RequiredArgsConstructor
@Slf4j
public class AiServiceImpl implements AiService {

    @Value("classpath:systemText.txt")
    private Resource systemTextResource;

    private final RagService ragService;
    private final ChatMemory chatMemory = new InMemoryChatMemory();
    private final OpenAiChatModel openAiChatModel; // 注入 OpenAI 模型

    private String getSystemTextTemplate() {
        try {
            return StreamUtils.copyToString(systemTextResource.getInputStream(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new RuntimeException("读取系统提示词文件失败", e);
        }
    }

    @Override
    public String chat(String message, String conversationId) {

        String systemText = getSystemTextTemplate();

        // 使用 openAiChatModel 构建 ChatClient
        return ChatClient.create(openAiChatModel).prompt()
                .options(OpenAiChatOptions.builder().withModel("qwen3.5-plus").build()) // 显式指定对话模型
                .system(systemText)
                .user(message)
                .advisors(new MessageChatMemoryAdvisor(chatMemory))
                .advisors(new QuestionAnswerAdvisor(ragService.getVectorStore(), SearchRequest.defaults().withSimilarityThreshold(0.7))) // RAG
                .functions("searchViews", "searchHotels", "searchRestaurants") // Function Calling
                .advisors(a -> a.param("chat_memory_conversation_id", conversationId != null ? conversationId : "default")
                        .param("chat_memory_retrieve_size", 10))
                .call()
                .content();
    }

    @Override
    public String imageRecognition(MultipartFile file, String message) {
        try {
            var resource = new InputStreamResource(file.getInputStream());
            // 如果用户没有输入问题，使用默认提示词
            String promptText = (message != null && !message.trim().isEmpty()) 
                    ? message 
                    : "请识别这张图片中的内容，并给出相关的友好解答";

            return ChatClient.create(openAiChatModel).prompt()
                    .options(OpenAiChatOptions.builder().withModel("qwen-vl-plus").build())
                    .system(getSystemTextTemplate())
                    .user(u -> u.text(promptText)
                            .media(MimeTypeUtils.IMAGE_JPEG, resource))
                    .call()
                    .content();
        } catch (IOException e) {
            throw new RuntimeException("图片处理失败", e);
        }
    }
}
