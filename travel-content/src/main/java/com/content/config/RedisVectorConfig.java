package com.content.config;

import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.vectorstore.RedisVectorStore;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RedisVectorConfig {

    @Bean
    public VectorStore vectorStore(EmbeddingModel embeddingModel) {
        // 根据你的 Spring AI 版本，这里直接使用 builder 构建 config
        return new RedisVectorStore(
                RedisVectorStore.RedisVectorStoreConfig.builder()
                        .withURI("redis://:123456@192.168.150.102:6379")
                        .withIndexName("travel-content-index")
                        .withPrefix("travel-content:")
                        .build(),
                embeddingModel,
                true // initializeSchema = true，自动建索引
        );
    }
}