package com.common.utils;

import cn.hutool.json.JSONUtil;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.*;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.fasterxml.jackson.datatype.jsr310.deser.LocalDateDeserializer;
import com.fasterxml.jackson.datatype.jsr310.deser.LocalDateTimeDeserializer;
import com.fasterxml.jackson.datatype.jsr310.ser.LocalDateSerializer;
import com.fasterxml.jackson.datatype.jsr310.ser.LocalDateTimeSerializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.IOException;
import java.lang.reflect.Type;
import java.net.URL;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * Jackson JSON 工具类
 * 支持：对象与JSON互转、文件读写、泛型处理、日期时间处理
 */
public class JsonUtils extends JSONUtil {
    private static final Logger log = LoggerFactory.getLogger(JsonUtils.class);

    // 默认日期时间格式
    private static final String DEFAULT_DATE_FORMAT = "yyyy-MM-dd HH:mm:ss";
    private static final String DEFAULT_LOCAL_DATE_FORMAT = "yyyy-MM-dd";
    private static final String DEFAULT_LOCAL_DATE_TIME_FORMAT = "yyyy-MM-dd HH:mm:ss";

    // 单例 ObjectMapper
    private static volatile ObjectMapper objectMapper;

    /**
     * 获取配置好的 ObjectMapper 实例
     */
    public static ObjectMapper getObjectMapper() {
        if (objectMapper == null) {
            synchronized (JsonUtils.class) {
                if (objectMapper == null) {
                    objectMapper = createObjectMapper();
                }
            }
        }
        return objectMapper;
    }

    /**
     * 创建并配置 ObjectMapper
     */
    private static ObjectMapper createObjectMapper() {
        ObjectMapper mapper = new ObjectMapper();

        // 基本配置
        mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
        mapper.configure(SerializationFeature.FAIL_ON_EMPTY_BEANS, false);
        mapper.configure(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS, false);
        mapper.configure(MapperFeature.SORT_PROPERTIES_ALPHABETICALLY, true);

        // 日期格式
        mapper.setDateFormat(new SimpleDateFormat(DEFAULT_DATE_FORMAT));
        mapper.setTimeZone(TimeZone.getTimeZone("Asia/Shanghai"));

        // 空值处理
        mapper.setSerializationInclusion(JsonInclude.Include.NON_NULL);

        // 注册 Java 8 时间模块
        registerJavaTimeModule(mapper);

        return mapper;
    }

    /**
     * 注册 Java 8 时间模块
     */
    private static void registerJavaTimeModule(ObjectMapper mapper) {
        JavaTimeModule javaTimeModule = new JavaTimeModule();

        // 配置 LocalDate 序列化/反序列化
        DateTimeFormatter localDateFormatter = DateTimeFormatter.ofPattern(DEFAULT_LOCAL_DATE_FORMAT);
        javaTimeModule.addSerializer(LocalDate.class, new LocalDateSerializer(localDateFormatter));
        javaTimeModule.addDeserializer(LocalDate.class, new LocalDateDeserializer(localDateFormatter));

        // 配置 LocalDateTime 序列化/反序列化
        DateTimeFormatter localDateTimeFormatter = DateTimeFormatter.ofPattern(DEFAULT_LOCAL_DATE_TIME_FORMAT);
        javaTimeModule.addSerializer(LocalDateTime.class, new LocalDateTimeSerializer(localDateTimeFormatter));
        javaTimeModule.addDeserializer(LocalDateTime.class, new LocalDateTimeDeserializer(localDateTimeFormatter));

        mapper.registerModule(javaTimeModule);
    }

    /**
     * 创建新的 ObjectMapper（自定义配置）
     */
    public static ObjectMapper createNewObjectMapper() {
        return createObjectMapper();
    }

    // ==================== 基础转换方法 ====================

    /**
     * 对象转 JSON 字符串
     *
     * @param obj 对象
     * @return JSON 字符串
     */
    public static String toJson(Object obj) {
        try {
            return getObjectMapper().writeValueAsString(obj);
        } catch (JsonProcessingException e) {
            log.error("对象转JSON失败", e);
            throw new JsonException("对象转JSON失败", e);
        }
    }

    /**
     * 对象转美化 JSON 字符串
     *
     * @param obj 对象
     * @return 美化后的 JSON 字符串
     */
    public static String toPrettyJson(Object obj) {
        try {
            return getObjectMapper().writerWithDefaultPrettyPrinter().writeValueAsString(obj);
        } catch (JsonProcessingException e) {
            log.error("对象转美化JSON失败", e);
            throw new JsonException("对象转美化JSON失败", e);
        }
    }

    /**
     * JSON 字符串转对象
     *
     * @param json  JSON 字符串
     * @param clazz 目标类
     * @param <T>   泛型类型
     * @return 对象
     */
    public static <T> T fromJson(String json, Class<T> clazz) {
        if (json == null || json.trim().isEmpty()) {
            return null;
        }
        try {
            return getObjectMapper().readValue(json, clazz);
        } catch (JsonProcessingException e) {
            log.error("JSON转对象失败: {}, class: {}", json, clazz.getName(), e);
            throw new JsonException("JSON转对象失败", e);
        }
    }

    /**
     * JSON 字符串转对象（安全模式，解析失败返回null）
     *
     * @param json  JSON 字符串
     * @param clazz 目标类
     * @param <T>   泛型类型
     * @return 对象或null
     */
    public static <T> T fromJsonSafely(String json, Class<T> clazz) {
        try {
            return fromJson(json, clazz);
        } catch (Exception e) {
            log.warn("JSON解析失败，返回null: {}", json, e);
            return null;
        }
    }

    // ==================== 集合转换 ====================

    /**
     * JSON 字符串转 List
     *
     * @param json        JSON 字符串
     * @param elementType List 元素类型
     * @param <T>         泛型类型
     * @return List 集合
     */
    public static <T> List<T> fromJsonList(String json, Class<T> elementType) {
        if (json == null || json.trim().isEmpty()) {
            return Collections.emptyList();
        }
        try {
            JavaType javaType = getObjectMapper().getTypeFactory()
                    .constructCollectionType(List.class, elementType);
            return getObjectMapper().readValue(json, javaType);
        } catch (JsonProcessingException e) {
            log.error("JSON转List失败: {}, elementType: {}", json, elementType.getName(), e);
            throw new JsonException("JSON转List失败", e);
        }
    }

    /**
     * JSON 字符串转 Set
     *
     * @param json        JSON 字符串
     * @param elementType Set 元素类型
     * @param <T>         泛型类型
     * @return Set 集合
     */
    public static <T> Set<T> fromJsonSet(String json, Class<T> elementType) {
        if (json == null || json.trim().isEmpty()) {
            return Collections.emptySet();
        }
        try {
            JavaType javaType = getObjectMapper().getTypeFactory()
                    .constructCollectionType(Set.class, elementType);
            return getObjectMapper().readValue(json, javaType);
        } catch (JsonProcessingException e) {
            log.error("JSON转Set失败: {}, elementType: {}", json, elementType.getName(), e);
            throw new JsonException("JSON转Set失败", e);
        }
    }

    /**
     * JSON 字符串转 Map
     *
     * @param json       JSON 字符串
     * @param keyClass   Map key 类型
     * @param valueClass Map value 类型
     * @param <K>        key 泛型
     * @param <V>        value 泛型
     * @return Map
     */
    public static <K, V> Map<K, V> fromJsonMap(String json, Class<K> keyClass, Class<V> valueClass) {
        if (json == null || json.trim().isEmpty()) {
            return Collections.emptyMap();
        }
        try {
            JavaType javaType = getObjectMapper().getTypeFactory()
                    .constructMapType(Map.class, keyClass, valueClass);
            return getObjectMapper().readValue(json, javaType);
        } catch (JsonProcessingException e) {
            log.error("JSON转Map失败: {}, keyClass: {}, valueClass: {}",
                    json, keyClass.getName(), valueClass.getName(), e);
            throw new JsonException("JSON转Map失败", e);
        }
    }

    // ==================== 泛型转换 ====================

    /**
     * JSON 字符串转泛型对象（使用 TypeReference）
     *
     * @param json    JSON 字符串
     * @param typeRef 类型引用
     * @param <T>     泛型类型
     * @return 泛型对象
     */
    public static <T> T fromJson(String json, TypeReference<T> typeRef) {
        if (json == null || json.trim().isEmpty()) {
            return null;
        }
        try {
            return getObjectMapper().readValue(json, typeRef);
        } catch (JsonProcessingException e) {
            log.error("JSON转泛型对象失败: {}, typeRef: {}", json, typeRef.getType(), e);
            throw new JsonException("JSON转泛型对象失败", e);
        }
    }

    /**
     * JSON 字符串转泛型对象（使用 Type）
     *
     * @param json JSON 字符串
     * @param type 类型
     * @param <T>  泛型类型
     * @return 泛型对象
     */
    public static <T> T fromJson(String json, Type type) {
        if (json == null || json.trim().isEmpty()) {
            return null;
        }
        try {
            return getObjectMapper().readValue(json, getObjectMapper().constructType(type));
        } catch (JsonProcessingException e) {
            log.error("JSON转Type对象失败: {}, type: {}", json, type.getTypeName(), e);
            throw new JsonException("JSON转Type对象失败", e);
        }
    }

    // ==================== JsonNode 操作 ====================

    /**
     * 解析 JSON 为 JsonNode
     *
     * @param json JSON 字符串
     * @return JsonNode
     */
    public static JsonNode parse(String json) {
        if (json == null || json.trim().isEmpty()) {
            return null;
        }
        try {
            return getObjectMapper().readTree(json);
        } catch (JsonProcessingException e) {
            log.error("解析JSON为JsonNode失败: {}", json, e);
            throw new JsonException("解析JSON为JsonNode失败", e);
        }
    }

    /**
     * 从 JsonNode 中提取值
     *
     * @param node      JsonNode
     * @param fieldName 字段名
     * @param clazz     目标类型
     * @param <T>       泛型类型
     * @return 字段值
     */
    public static <T> T getValueFromNode(JsonNode node, String fieldName, Class<T> clazz) {
        if (node == null || !node.has(fieldName)) {
            return null;
        }
        try {
            JsonNode fieldNode = node.get(fieldName);
            return getObjectMapper().treeToValue(fieldNode, clazz);
        } catch (JsonProcessingException e) {
            log.error("从JsonNode提取字段失败: {}, field: {}", node, fieldName, e);
            throw new JsonException("从JsonNode提取字段失败", e);
        }
    }

    /**
     * 从 JsonNode 中提取 List
     *
     * @param node        JsonNode
     * @param fieldName   字段名
     * @param elementType List 元素类型
     * @param <T>         泛型类型
     * @return List
     */
    public static <T> List<T> getListFromNode(JsonNode node, String fieldName, Class<T> elementType) {
        JsonNode arrayNode = node != null ? node.get(fieldName) : null;
        if (arrayNode == null || !arrayNode.isArray()) {
            return Collections.emptyList();
        }

        List<T> result = new ArrayList<>();
        for (JsonNode elementNode : arrayNode) {
            try {
                T element = getObjectMapper().treeToValue(elementNode, elementType);
                result.add(element);
            } catch (JsonProcessingException e) {
                log.warn("解析JsonNode数组元素失败", e);
            }
        }
        return result;
    }

    /**
     * 对象转 JsonNode
     *
     * @param obj 对象
     * @return JsonNode
     */
    public static JsonNode toJsonNode(Object obj) {
        return getObjectMapper().valueToTree(obj);
    }

    // ==================== 文件操作 ====================

    /**
     * 读取 JSON 文件转对象
     *
     * @param file  文件
     * @param clazz 目标类
     * @param <T>   泛型类型
     * @return 对象
     */
    public static <T> T readFromFile(File file, Class<T> clazz) {
        if (file == null || !file.exists()) {
            return null;
        }
        try {
            return getObjectMapper().readValue(file, clazz);
        } catch (IOException e) {
            log.error("读取JSON文件失败: {}", file.getAbsolutePath(), e);
            throw new JsonException("读取JSON文件失败", e);
        }
    }

    /**
     * 读取 JSON 文件转对象（使用泛型）
     *
     * @param file    文件
     * @param typeRef 类型引用
     * @param <T>     泛型类型
     * @return 对象
     */
    public static <T> T readFromFile(File file, TypeReference<T> typeRef) {
        if (file == null || !file.exists()) {
            return null;
        }
        try {
            return getObjectMapper().readValue(file, typeRef);
        } catch (IOException e) {
            log.error("读取JSON文件失败: {}", file.getAbsolutePath(), e);
            throw new JsonException("读取JSON文件失败", e);
        }
    }

    /**
     * 从文件路径读取 JSON
     *
     * @param filePath 文件路径
     * @param clazz    目标类
     * @param <T>      泛型类型
     * @return 对象
     */
    public static <T> T readFromFile(String filePath, Class<T> clazz) {
        return readFromFile(new File(filePath), clazz);
    }

    /**
     * 从资源文件读取 JSON
     *
     * @param resourcePath 资源路径
     * @param clazz        目标类
     * @param <T>          泛型类型
     * @return 对象
     */
    public static <T> T readFromResource(String resourcePath, Class<T> clazz) {
        try {
            URL resource = JsonUtils.class.getClassLoader().getResource(resourcePath);
            if (resource == null) {
                return null;
            }
            return getObjectMapper().readValue(resource, clazz);
        } catch (IOException e) {
            log.error("读取资源JSON文件失败: {}", resourcePath, e);
            throw new JsonException("读取资源JSON文件失败", e);
        }
    }

    /**
     * 写入对象到 JSON 文件
     *
     * @param file 文件
     * @param obj  对象
     */
    public static void writeToFile(File file, Object obj) {
        writeToFile(file, obj, false);
    }

    /**
     * 写入对象到 JSON 文件
     *
     * @param file        文件
     * @param obj         对象
     * @param prettyPrint 是否美化输出
     */
    public static void writeToFile(File file, Object obj, boolean prettyPrint) {
        if (file == null) {
            throw new IllegalArgumentException("文件不能为null");
        }

        // 创建父目录
        File parentDir = file.getParentFile();
        if (parentDir != null && !parentDir.exists()) {
            parentDir.mkdirs();
        }

        try {
            ObjectWriter writer = prettyPrint
                    ? getObjectMapper().writerWithDefaultPrettyPrinter()
                    : getObjectMapper().writer();
            writer.writeValue(file, obj);
        } catch (IOException e) {
            log.error("写入JSON文件失败: {}", file.getAbsolutePath(), e);
            throw new JsonException("写入JSON文件失败", e);
        }
    }

    /**
     * 写入对象到文件路径
     *
     * @param filePath 文件路径
     * @param obj      对象
     */
    public static void writeToFile(String filePath, Object obj) {
        writeToFile(new File(filePath), obj);
    }

    // ==================== 其他实用方法 ====================

    /**
     * 深拷贝对象（通过JSON序列化）
     *
     * @param obj   原对象
     * @param clazz 目标类
     * @param <T>   泛型类型
     * @return 深拷贝对象
     */
    public static <T> T deepCopy(T obj, Class<T> clazz) {
        if (obj == null) {
            return null;
        }
        String json = toJson(obj);
        return fromJson(json, clazz);
    }

    /**
     * 深拷贝对象（使用泛型）
     *
     * @param obj     原对象
     * @param typeRef 类型引用
     * @param <T>     泛型类型
     * @return 深拷贝对象
     */
    public static <T> T deepCopy(T obj, TypeReference<T> typeRef) {
        if (obj == null) {
            return null;
        }
        String json = toJson(obj);
        return fromJson(json, typeRef);
    }

    /**
     * 合并两个对象（通过JSON合并）
     *
     * @param source 源对象
     * @param target 目标对象
     * @param clazz  类型
     * @param <T>    泛型类型
     * @return 合并后的对象
     */
    public static <T> T merge(T source, T target, Class<T> clazz) {
        if (source == null) return target;
        if (target == null) return source;

        try {
            JsonNode sourceNode = toJsonNode(source);
            JsonNode targetNode = toJsonNode(target);

            // 合并JsonNode（target覆盖source）
            JsonNode mergedNode = mergeJsonNodes(sourceNode, targetNode);
            return getObjectMapper().treeToValue(mergedNode, clazz);
        } catch (JsonProcessingException e) {
            log.error("合并对象失败", e);
            throw new JsonException("合并对象失败", e);
        }
    }

    /**
     * 合并两个JsonNode
     */
    private static JsonNode mergeJsonNodes(JsonNode source, JsonNode target) {
        if (source == null) return target;
        if (target == null) return source;

        // 这里使用简单的合并策略：target覆盖source
        // 你可以根据需要实现更复杂的合并逻辑
        return target.deepCopy();
    }

    /**
     * 验证 JSON 字符串是否有效
     *
     * @param json JSON 字符串
     * @return 是否有效
     */
    public static boolean isValidJson(String json) {
        if (json == null || json.trim().isEmpty()) {
            return false;
        }
        try {
            getObjectMapper().readTree(json);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * 获取 JSON 字符串的格式化版本
     *
     * @param json JSON 字符串
     * @return 格式化后的JSON
     */
    public static String formatJson(String json) {
        if (!isValidJson(json)) {
            return json;
        }
        try {
            JsonNode node = parse(json);
            return toPrettyJson(node);
        } catch (Exception e) {
            return json;
        }
    }

    // ==================== 自定义异常 ====================

    /**
     * JSON 操作异常
     */
    public static class JsonException extends RuntimeException {
        public JsonException(String message) {
            super(message);
        }

        public JsonException(String message, Throwable cause) {
            super(message, cause);
        }
    }

}