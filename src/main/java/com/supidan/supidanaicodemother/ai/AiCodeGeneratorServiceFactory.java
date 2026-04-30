package com.supidan.supidanaicodemother.ai;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import com.supidan.supidanaicodemother.ai.tools.ToolManager;
import com.supidan.supidanaicodemother.enums.CodeGenTypeEnum;
import com.supidan.supidanaicodemother.exception.BusinessException;
import com.supidan.supidanaicodemother.exception.ErrorCode;
import com.supidan.supidanaicodemother.service.ChatHistoryService;
import dev.langchain4j.community.store.memory.chat.redis.RedisChatMemoryStore;
import dev.langchain4j.data.message.ToolExecutionResultMessage;
import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.chat.StreamingChatModel;
import dev.langchain4j.service.AiServices;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import com.supidan.supidanaicodemother.utils.SpringContextUtil;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;

@Configuration
@Slf4j
public class AiCodeGeneratorServiceFactory {

    @Resource
    private ChatModel chatModel;
    @Resource
    private StreamingChatModel reasoningStreamingChatModel;
    @Resource
    private StreamingChatModel openAiStreamingChatModel;
    @Resource
    private RedisChatMemoryStore redisChatMemoryStore;
   @Resource
    private ChatHistoryService chatHistoryService;
   @Resource
   private ToolManager toolManager;

    private final Cache<String,AiCodenGeneratorService> serviceCache = Caffeine.newBuilder()
            .maximumSize(1000)
            .expireAfterWrite(Duration.ofMinutes(30))
            .expireAfterAccess(Duration.ofMinutes(10))
            .removalListener((key, value, cause) -> {
                log.debug("AI 服务实例被移除，缓存键: {}, 原因: {}", key,cause);
            })
            .build();


    public AiCodenGeneratorService createAiCodeGeneratorService(long appId, CodeGenTypeEnum codeGenType) {
        log.info("为 appId 创建 AI 服务实例，appId: {}", appId);
        MessageWindowChatMemory chatMemory =  MessageWindowChatMemory
                .builder()
                .id(appId)
                .maxMessages(20)
                .chatMemoryStore(redisChatMemoryStore)
                .build();
        chatHistoryService.loadChatHistoryToMemory(appId, chatMemory, 20);
        return switch (codeGenType){
            case VUE_PROJECT ->{
                // 使用多例模式的 SreamingChatModel 解决并发问题
                StreamingChatModel reasoningStreamingChatModel = SpringContextUtil.getBean("reasoningStreamingChatModelPrototype",StreamingChatModel.class);
                yield AiServices.builder(AiCodenGeneratorService.class)
                        .chatModel(chatModel)
                        .streamingChatModel(reasoningStreamingChatModel)
                        .tools(toolManager.getAllTools())
                        .chatMemory(chatMemory)
                        .hallucinatedToolNameStrategy(toolExecutionRequest -> ToolExecutionResultMessage.from(
                                toolExecutionRequest,"Error: there is no tool called " + toolExecutionRequest.name()
                        ))
                        .build();
            }
            case HTML,MULTI_FILE -> {
                StreamingChatModel openAiStreamingChatModel = SpringContextUtil.getBean("openAiStreamingChatModel",StreamingChatModel.class);
                yield AiServices.builder(AiCodenGeneratorService.class)
                    .chatModel(chatModel)
                    .streamingChatModel(openAiStreamingChatModel)
                    .chatMemory(chatMemory)
                    .build();
            }
            default -> throw new BusinessException(ErrorCode.SYSTEM_ERROR, "不支持的代码生成类型: "+ codeGenType.getValue());
        };
    }

    /**
     *  根据 appId 获取 AI 服务实例(带缓存)为了兼容历史逻辑
     * @param appId
     * @return
     */
    public AiCodenGeneratorService getAiCodeGeneratorService(long appId) {
        return getAiCodeGeneratorService(appId, CodeGenTypeEnum.HTML);
    }

    /**
     *  根据 appId 和代码生成类型获取 AI 服务实例(带缓存)
     * @param appId
     * @param codeGenType
     * @return
     */
    public AiCodenGeneratorService getAiCodeGeneratorService(long appId, CodeGenTypeEnum codeGenType) {
        String cacheKey = buildCacheKey(appId, codeGenType);
        return serviceCache.get(cacheKey,key -> createAiCodeGeneratorService(appId, codeGenType));
    }
    /**
     * 默认提供一个 Bean
     */
    @Bean
    public AiCodenGeneratorService aiCodeGeneratorService() {
        return getAiCodeGeneratorService(0L);
    }

    private String buildCacheKey(long appId, CodeGenTypeEnum codeGenType) {
        return appId + "_" + codeGenType;
    }
}
