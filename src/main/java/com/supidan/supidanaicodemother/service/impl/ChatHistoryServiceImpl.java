package com.supidan.supidanaicodemother.service.impl;
import java.time.LocalDateTime;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.stream.StreamUtil;
import cn.hutool.core.util.StrUtil;
import com.mybatisflex.core.paginate.Page;
import com.mybatisflex.core.query.QueryWrapper;
import com.mybatisflex.spring.service.impl.ServiceImpl;
import com.supidan.supidanaicodemother.constant.UserConstant;
import com.supidan.supidanaicodemother.entity.dto.chathistory.ChatHistoryQueryRequest;
import com.supidan.supidanaicodemother.entity.po.App;
import com.supidan.supidanaicodemother.entity.po.ChatHistory;
import com.supidan.supidanaicodemother.entity.po.User;
import com.supidan.supidanaicodemother.enums.ChatHistoryMessageTypeEnum;
import com.supidan.supidanaicodemother.exception.ErrorCode;
import com.supidan.supidanaicodemother.exception.ThrowUtils;
import com.supidan.supidanaicodemother.mapper.ChatHistoryMapper;
import com.supidan.supidanaicodemother.service.AppService;
import com.supidan.supidanaicodemother.service.ChatHistoryService;
import dev.langchain4j.data.message.AiMessage;
import dev.langchain4j.data.message.UserMessage;
import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import dev.langchain4j.model.openai.internal.chat.AssistantMessage;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

import java.io.Serializable;
import java.util.List;

/**
 * 对话历史 服务层实现。
 *
 * @author <a href="https://github.com/3128837476-hug">程序员supidan</a>
 */
@Slf4j
@Service
public class ChatHistoryServiceImpl extends ServiceImpl<ChatHistoryMapper, ChatHistory>  implements ChatHistoryService{



    @Resource
    @Lazy
    private AppService appService;


    @Override
    public boolean addChatMessage(Long appId, String message, String messageType, Long userId) {
        //1.参数校验
        ThrowUtils.throwIf(appId == null || appId<0, ErrorCode.PARAMS_ERROR ,"appId 不能为空");
        ThrowUtils.throwIf(StrUtil.isBlank(message), ErrorCode.PARAMS_ERROR ,"message 不能为空");
        ThrowUtils.throwIf(StrUtil.isBlank(messageType), ErrorCode.PARAMS_ERROR ,"messageType 不能为空");
        ThrowUtils.throwIf(userId == null || userId<0, ErrorCode.PARAMS_ERROR ,"userId 不能为空");
        //2.验证消息类型是否有效
        ChatHistoryMessageTypeEnum messageTypeEnum = ChatHistoryMessageTypeEnum.getEnumByValue(messageType);
        ThrowUtils.throwIf(messageTypeEnum == null, ErrorCode.PARAMS_ERROR ,"messageType 无效");
        ChatHistory chatHistory = ChatHistory.builder()
                .appId(appId)
                .message(message)
                .meesagetype(messageType)
                .userId(userId)
                .build();
        //3.保存消息
        return this.save(chatHistory);
    }



    /**
     * 获取查询包装类
     * @param chatHistoryQueryRequest
     * @return
     */
    @Override
    public QueryWrapper getQueryWrapper(ChatHistoryQueryRequest chatHistoryQueryRequest) {
        QueryWrapper queryWrapper = QueryWrapper.create();
        if (chatHistoryQueryRequest == null){
            return queryWrapper;
        }
        Long id = chatHistoryQueryRequest.getId();
        String message = chatHistoryQueryRequest.getMessage();
        String messageType = chatHistoryQueryRequest.getMessageType();
        Long appId = chatHistoryQueryRequest.getAppId();
        Long userId = chatHistoryQueryRequest.getUserId();
        LocalDateTime lastCreateTime = chatHistoryQueryRequest.getLastCreateTime();
        String sortField = chatHistoryQueryRequest.getSortField();
        String sortOrder = chatHistoryQueryRequest.getSortOrder();
        // 添加查询条件 - 只在参数非空时添加
        if (id != null) {
            queryWrapper.eq("id", id);
        }
        if (StrUtil.isNotBlank(message)) {
            queryWrapper.eq("message", message);
        }
        if (StrUtil.isNotBlank(messageType)) {
            queryWrapper.eq("messageType", messageType);
        }
        if (appId != null) {
            queryWrapper.eq("appId", appId);
        }
        if (userId != null) {
            queryWrapper.eq("userId", userId);
        }
        //游标查询逻辑- 只使用ctreatime 作为游标
        if (lastCreateTime != null){
            queryWrapper.lt("createTime", lastCreateTime);
        }
        //排序
        if (StrUtil.isNotBlank(sortField)){
            queryWrapper.orderBy(sortField, "ascend".equals(sortOrder));
        }
        else{
            //默认按createTime排序
            queryWrapper.orderBy("createTime", false);
        }
        return queryWrapper;
    }

    @Override
    public boolean deleteByAppId(Long appId) {
        ThrowUtils.throwIf(appId == null || appId<=0, ErrorCode.PARAMS_ERROR ,"id 不能为空");
        QueryWrapper queryWrapper = QueryWrapper.create().eq("appId", appId);
        return this.remove(queryWrapper);
    }

    @Override
    public Page<ChatHistory> listAppChatHistoryByPage(Long appId, int pageSize, LocalDateTime lastCreateTime, User loginUser) {
        ThrowUtils.throwIf(appId == null || appId<=0, ErrorCode.PARAMS_ERROR ,"id 不能为空");
        ThrowUtils.throwIf(pageSize <= 0 || pageSize > 50, ErrorCode.NO_AUTH_ERROR,"页面大小必须在1-50之间");
        ThrowUtils.throwIf(loginUser == null, ErrorCode.NO_AUTH_ERROR,"用户未登录");
        //权限校验(只有应用的创建者和管理员才能查看)
        App app = appService.getById(appId);
        ThrowUtils.throwIf(app == null, ErrorCode.NO_AUTH_ERROR,"应用不存在");
        boolean isAdmin = UserConstant.ADMIN_ROLE.equals(loginUser.getUserRole());
        boolean isCreator = app.getUserId().equals(loginUser.getId());
        //构建查询条件
        ChatHistoryQueryRequest queryRequest = new ChatHistoryQueryRequest();
        queryRequest.setAppId(appId);
        queryRequest.setLastCreateTime(lastCreateTime);
        QueryWrapper queryWrapper = getQueryWrapper(queryRequest);
        return this.page(Page.of(1, pageSize), queryWrapper);
    }

    @Override
    public int loadChatHistoryToMemory(Long appId, MessageWindowChatMemory chatMemory, int maxCount) {
        try {
            //直接构造查询条件
            QueryWrapper queryWrapper = QueryWrapper.create()
                    .eq(ChatHistory::getAppId, appId)
                    .orderBy(ChatHistory::getCreateTime, false)
                    .limit(1, maxCount);
            List<ChatHistory> historyList = this.list(queryWrapper);
            if (CollUtil.isEmpty(historyList)) {
                return 0;
            }
            // 反转列表，确保按照时间正序(老的在前，新的在后)
            historyList = historyList.reversed();
            //按时间顺序添加到记忆中
            int loadedCount = 0;
            chatMemory.clear();
            for (ChatHistory chatHistory : historyList){
                if (ChatHistoryMessageTypeEnum.USER.getValue().equals(chatHistory.getMeesagetype())){
                    chatMemory.add(UserMessage.from(chatHistory.getMessage()));
                    loadedCount++;
                }
                else if (ChatHistoryMessageTypeEnum.AI.getValue().equals(chatHistory.getMeesagetype())){
                    chatMemory.add(AiMessage.from(chatHistory.getMessage()));
                    loadedCount++;
                }
            }
            log.info("成功加载 {} 条对话历史到内存", loadedCount);
            return loadedCount;
        }
        catch (Exception e) {
            log.error("加载对话历史到内存失败, appId: {}, error: {}", appId, e.getMessage(), e);
            return 0;
        }
    }

}
