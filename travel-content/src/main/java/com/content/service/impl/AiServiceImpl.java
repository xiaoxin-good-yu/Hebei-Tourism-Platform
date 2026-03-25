package com.content.service.impl;

import com.content.ai.rag.RagService;
import com.content.domain.vo.HotelHotVO;
import com.content.domain.vo.ViewHotVO;
import com.content.service.AiService;
import com.content.service.HotelService;
import com.content.service.ViewService;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.client.advisor.QuestionAnswerAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.InMemoryChatMemory;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.ai.openai.OpenAiChatOptions;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.core.io.InputStreamResource;
import org.springframework.stereotype.Service;
import org.springframework.util.MimeTypeUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AiServiceImpl implements AiService {

    private final ViewService viewService;
    private final HotelService hotelService;
    private final RagService ragService;
    private final ChatMemory chatMemory = new InMemoryChatMemory();
    private final OpenAiChatModel openAiChatModel; // 注入 OpenAI 模型

    @Override
    public String chat(String message, String conversationId) {
        // Fetch local knowledge
        List<ViewHotVO> hotViews = viewService.viewHotListQuery();
        List<HotelHotVO> hotHotels = hotelService.hotelHotListQuery();

        String viewsStr = hotViews.stream()
                .map(v -> v.getViewName() + "(价格:" + v.getCost() + ")")
                .collect(Collectors.joining(", "));
                
        String hotelsStr = hotHotels.stream()
                .map(h -> h.getHotelName() + "(价格:" + h.getCost() + ")")
                .collect(Collectors.joining(", "));

        String systemText = String.format("""
                你是一个河北旅游智能助手，可以为用户提供景点推荐、酒店查询、行程规划等服务。
                当前系统日期： %s
                
                你拥有以下能力：
                1. 本地热门数据：可以参考下方的热门景点和酒店列表。
                2. 知识库：关于景点历史、酒店特色的详细信息，请参考上下文中的知识库内容。
                3. 工具能力：查询具体的景点或酒店列表，请优先调用工具（Function Calling）。
                4. 网络搜索：对于美食、特产、天气或其他本地数据库中没有的信息，请利用你的通用知识库和网络搜索能力进行回答，不要局限于本地数据。
                
                本地热门景点：
                %s
                
                本地热门酒店：
                %s
                
                请注意：如果用户询问美食，请根据你对河北当地美食的了解进行推荐，不需要查找本地数据库。
                """, LocalDate.now(), viewsStr, hotelsStr);

        // 使用 openAiChatModel 构建 ChatClient
        return ChatClient.create(openAiChatModel).prompt()
                .options(OpenAiChatOptions.builder().withModel("qwen3.5-plus").build()) // 显式指定对话模型
                .system(systemText)
                .user(message)
                .advisors(new MessageChatMemoryAdvisor(chatMemory))
                .advisors(new QuestionAnswerAdvisor(ragService.getVectorStore(), SearchRequest.defaults())) // RAG
                .functions("searchViews", "searchHotels") // Function Calling
                .advisors(a -> a.param("chat_memory_conversation_id", conversationId != null ? conversationId : "default")
                        .param("chat_memory_retrieve_size", 10))
                .call()
                .content();
    }

    @Override
    public String imageRecognition(MultipartFile file) {
        try {
            var resource = new InputStreamResource(file.getInputStream());
            return ChatClient.create(openAiChatModel).prompt()
                    .options(OpenAiChatOptions.builder().withModel("qwen-vl-plus").build())
                    .user(u -> u.text("请识别这张图片中的景点或内容，并给出相关的旅游建议。")
                            .media(MimeTypeUtils.IMAGE_JPEG, resource))
                    .call()
                    .content();
        } catch (IOException e) {
            throw new RuntimeException("图片处理失败", e);
        }
    }
}
