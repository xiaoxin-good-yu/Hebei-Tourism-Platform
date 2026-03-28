package com.content.ai.rag;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.content.domain.po.Hotel;
import com.content.domain.po.Restaurant;
import com.content.domain.po.View;
import com.content.service.HotelService;
import com.content.service.RestaurantService;
import com.content.service.ViewService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.document.Document;
import org.springframework.ai.reader.TextReader;
import org.springframework.ai.reader.pdf.PagePdfDocumentReader;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

@Service
@RequiredArgsConstructor
@Slf4j
public class RagService implements CommandLineRunner {

    private final VectorStore vectorStore;
    private final ViewService viewService;
    private final HotelService hotelService;
    private final RestaurantService restaurantService;

    public VectorStore getVectorStore() {
        return vectorStore;
    }

    @Override
    public void run(String... args) throws Exception {
        // 异步初始化向量库，防止阻塞 Spring Boot 主线程启动
        CompletableFuture.runAsync(() -> {
            try {
                log.info("Using RedisVectorStore. Schema is auto-initialized by Spring AI.");
                // Redis 是持久化的，不需要每次启动都从文件加载。
                // 如果需要重新全量构建向量库，可以通过手动调用 refreshKnowledgeBase() 或暴露一个 API 触发。
                // 为了演示或避免初次启动为空，这里可以加一个简单的查询探测：
                // 如果库里完全没有数据，则执行一次初始化（注意：大批量数据时可能会比较慢）
                if (vectorStore.similaritySearch("test").isEmpty()) {
                    log.info("Redis vector store seems empty. Starting initialization from database...");
                    refreshKnowledgeBase();
                } else {
                    log.info("Redis vector store already contains data. Skip initialization.");
                }
            } catch (Exception e) {
                log.error("Error occurred during RagService initialization: ", e);
            }
        });
    }

    public void refreshKnowledgeBase() {
        // 每次处理 100 条数据，防止内存溢出和 API 超载
        int batchSize = 100;

        // 1. 分批加载并处理景点数据
        processViewsInBatches(batchSize);

        // 2. 分批加载并处理酒店数据
        processHotelsInBatches(batchSize);

        // 3. 分批加载并处理餐厅数据
        processRestaurantsInBatches(batchSize);
        
        log.info("Redis Vector store fully refreshed.");
    }

    private void processViewsInBatches(int batchSize) {
        long total = viewService.count();
        if (total == 0) return;
        long pages = (total + batchSize - 1) / batchSize;

        for (int i = 1; i <= pages; i++) {
            List<Document> documents = new ArrayList<>();
            Page<View> page = viewService.page(new Page<>(i, batchSize));
            
            for (View view : page.getRecords()) {
                if (view.getDescription() != null && !view.getDescription().isEmpty()) {
                    String content = String.format("景点名称：%s\n城市：%s\n区县：%s\n地址：%s\n营业时间：%s\n联系电话：%s\n人均消费：%s\n介绍：%s",
                            view.getName(), view.getCityName(), view.getAdName(), view.getAddress(),
                            view.getOpenTimeWeek(), view.getTel(), view.getCost(), view.getDescription());

                    // 使用唯一标识符 (类型+主键) 避免重复数据
                    String docId = "view:" + view.getViewId();
                    Document doc = new Document(docId, content, Map.of(
                            "type", "view",
                            "id", view.getViewId(),
                            "name", view.getName(),
                            "city", view.getCityName() != null ? view.getCityName() : ""
                    ));
                    documents.add(doc);
                }
            }
            
            if (!documents.isEmpty()) {
                try {
                    vectorStore.add(documents);
                    log.info("Successfully processed Views batch {}/{}", i, pages);
                } catch (Exception e) {
                    log.error("Failed to process Views batch {}/{}", i, pages, e);
                }
            }
        }
    }

    private void processHotelsInBatches(int batchSize) {
        long total = hotelService.count();
        if (total == 0) return;
        long pages = (total + batchSize - 1) / batchSize;

        for (int i = 1; i <= pages; i++) {
            List<Document> documents = new ArrayList<>();
            Page<Hotel> page = hotelService.page(new Page<>(i, batchSize));
            
            for (Hotel hotel : page.getRecords()) {
                if (hotel.getDescription() != null && !hotel.getDescription().isEmpty()) {
                    String content = String.format("酒店名称：%s\n城市：%s\n区县：%s\n营业时间：%s\n地址：%s\n起步价：%s\n特色：%s\n介绍：%s",
                            hotel.getName(), hotel.getCityName(), hotel.getAdName(),
                            hotel.getOpentimeWeek(), hotel.getAddress(), hotel.getMinPrice(),
                            hotel.getCharacteristic(), hotel.getDescription());

                    // 使用唯一标识符 (类型+主键) 避免重复数据
                    String docId = "hotel:" + hotel.getHotelId();
                    Document doc = new Document(docId, content, Map.of(
                            "type", "hotel",
                            "id", hotel.getHotelId(),
                            "name", hotel.getName(),
                            "city", hotel.getCityName() != null ? hotel.getCityName() : ""
                    ));
                    documents.add(doc);
                }
            }
            
            if (!documents.isEmpty()) {
                try {
                    vectorStore.add(documents);
                    log.info("Successfully processed Hotels batch {}/{}", i, pages);
                } catch (Exception e) {
                    log.error("Failed to process Hotels batch {}/{}", i, pages, e);
                }
            }
        }
    }

    private void processRestaurantsInBatches(int batchSize) {
        long total = restaurantService.count();
        if (total == 0) return;
        long pages = (total + batchSize - 1) / batchSize;

        for (int i = 1; i <= pages; i++) {
            List<Document> documents = new ArrayList<>();
            Page<Restaurant> page = restaurantService.page(new Page<>(i, batchSize));
            
            for (Restaurant restaurant : page.getRecords()) {
                String content = String.format("餐厅名称：%s\n城市：%s\n区县：%s\n地址：%s\n营业时间：%s\n起步价：%s\n联系电话：%s\n特色：%s",
                        restaurant.getName(), restaurant.getCityName(), restaurant.getAdName(),
                        restaurant.getAddress(), restaurant.getOpenTimeWeek(), restaurant.getCost(),
                        restaurant.getTel(), restaurant.getTag());

                // 使用唯一标识符 (类型+主键) 避免重复数据
                String docId = "restaurant:" + restaurant.getRestaurantId();
                Document doc = new Document(docId, content, Map.of(
                        "type", "restaurant",
                        "id", restaurant.getRestaurantId(),
                        "name", restaurant.getName(),
                        "city", restaurant.getCityName() != null ? restaurant.getCityName() : ""
                ));
                documents.add(doc);
            }
            
            if (!documents.isEmpty()) {
                try {
                    vectorStore.add(documents);
                    log.info("Successfully processed Restaurants batch {}/{}", i, pages);
                } catch (Exception e) {
                    log.error("Failed to process Restaurants batch {}/{}", i, pages, e);
                }
            }
        }
    }

    /**
     * 导入外部 TXT 或 Markdown 资料文件到向量库
     * @param filePath 临时文件的绝对路径
     * @param originalFilename 原始文件名，用于生成唯一ID
     */
    public void importExternalTextFile(String filePath, String originalFilename) {
        try {
            Resource resource = new FileSystemResource(filePath);

            // 1. 读取文档
            TextReader textReader = new TextReader(resource);
            textReader.getCustomMetadata().put("source", originalFilename);
            textReader.getCustomMetadata().put("type", "external_knowledge");
            List<Document> documents = textReader.get();

            // 2. 切分文档 (Chunking)
            TokenTextSplitter splitter = new TokenTextSplitter(800, 100, 5, 10000, true);
            List<Document> splitDocuments = splitter.apply(documents);

            // 为每个 chunk 生成确定性的唯一 ID，防止重复上传产生冗余数据
            List<Document> finalDocuments = new ArrayList<>();
            for (int i = 0; i < splitDocuments.size(); i++) {
                Document chunk = splitDocuments.get(i);
                String docId = "ext:" + originalFilename + ":chunk:" + i;
                finalDocuments.add(new Document(docId, chunk.getContent(), chunk.getMetadata()));
            }

            // 3. 存入向量库 (Redis会自动持久化)
            vectorStore.add(finalDocuments);

            log.info("成功导入外部资料 {}，共切分为 {} 个文档块", originalFilename, finalDocuments.size());
        } catch (Exception e) {
            log.error("导入外部资料失败: {}", originalFilename, e);
        }
    }

    /**
     * 导入外部 PDF 资料文件到向量库
     * @param pdfFilePath 临时文件的绝对路径
     * @param originalFilename 原始文件名，用于生成唯一ID
     */
    public void importExternalPdfFile(String pdfFilePath, String originalFilename) {
        try {
            Resource resource = new FileSystemResource(pdfFilePath);

            // 1. 读取 PDF 文档
            PagePdfDocumentReader pdfReader = new PagePdfDocumentReader(resource);
            List<Document> documents = pdfReader.get();

            // 2. 切分文档
            TokenTextSplitter splitter = new TokenTextSplitter();
            List<Document> splitDocuments = splitter.apply(documents);

            // 为每个 chunk 生成确定性的唯一 ID，防止重复上传产生冗余数据
            List<Document> finalDocuments = new ArrayList<>();
            for (int i = 0; i < splitDocuments.size(); i++) {
                Document chunk = splitDocuments.get(i);
                String docId = "pdf:" + originalFilename + ":chunk:" + i;
                // 将原文件名也放入元数据中，方便后续精准删除或过滤
                chunk.getMetadata().put("source", originalFilename);
                chunk.getMetadata().put("type", "external_pdf");
                finalDocuments.add(new Document(docId, chunk.getContent(), chunk.getMetadata()));
            }

            // 3. 存入向量库 (Redis会自动持久化)
            vectorStore.add(finalDocuments);

            log.info("成功导入 PDF 资料 {}，共切分为 {} 个文档块", originalFilename, finalDocuments.size());
        } catch (Exception e) {
            log.error("导入 PDF 资料失败: {}", originalFilename, e);
        }
    }
}
