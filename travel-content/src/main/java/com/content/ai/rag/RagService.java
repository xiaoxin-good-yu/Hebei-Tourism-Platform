package com.content.ai.rag;

import com.content.domain.po.Hotel;
import com.content.domain.po.View;
import com.content.service.HotelService;
import com.content.service.ViewService;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SimpleVectorStore;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class RagService {

    private final SimpleVectorStore vectorStore;
    private final ViewService viewService;
    private final HotelService hotelService;

    // 向量库文件路径
    private static final String VECTOR_STORE_FILE = "vector-store.json";

    public VectorStore getVectorStore() {
        return vectorStore;
    }

    @PostConstruct
    public void init() {
        File file = new File(VECTOR_STORE_FILE);
        if (file.exists()) {
            log.info("Loading existing vector store from file...");
            vectorStore.load(file);
        } else {
            log.info("Initializing vector store with data from database...");
            refreshKnowledgeBase();
        }
    }

    public void refreshKnowledgeBase() {
        List<Document> documents = new ArrayList<>();

        // 1. 加载景点数据
        try {
            List<View> views = viewService.list();
            for (View view : views) {
                if (view.getDescription() != null && !view.getDescription().isEmpty()) {
                    String content = String.format("景点名称：%s\n城市：%s\n地址：%s\n介绍：%s",
                            view.getName(), view.getCityName(), view.getAddress(), view.getDescription());
                    
                    Document doc = new Document(content, Map.of(
                            "type", "view",
                            "id", view.getViewId(),
                            "name", view.getName(),
                            "city", view.getCityName() != null ? view.getCityName() : ""
                    ));
                    documents.add(doc);
                }
            }
        } catch (Exception e) {
            log.error("Failed to load views for RAG", e);
        }

        // 2. 加载酒店数据
        try {
            List<Hotel> hotels = hotelService.list();
            for (Hotel hotel : hotels) {
                if (hotel.getDescription() != null && !hotel.getDescription().isEmpty()) {
                    String content = String.format("酒店名称：%s\n城市：%s\n地址：%s\n特色：%s\n介绍：%s",
                            hotel.getName(), hotel.getCityName(), hotel.getAddress(), 
                            hotel.getCharacteristic(), hotel.getDescription());
                    
                    Document doc = new Document(content, Map.of(
                            "type", "hotel",
                            "id", hotel.getHotelId(),
                            "name", hotel.getName(),
                            "city", hotel.getCityName() != null ? hotel.getCityName() : ""
                    ));
                    documents.add(doc);
                }
            }
        } catch (Exception e) {
            log.error("Failed to load hotels for RAG", e);
        }

        if (!documents.isEmpty()) {
            vectorStore.add(documents);
            // 保存到本地文件以便下次快速加载
            try {
                vectorStore.save(new File(VECTOR_STORE_FILE));
                log.info("Vector store saved with {} documents", documents.size());
            } catch (Exception e) {
                log.error("Failed to save vector store", e);
            }
        }
    }
}
