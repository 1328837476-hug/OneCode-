package com.supidan.supidanaicodemother.enums;

import cn.hutool.core.util.ObjectUtil;
import lombok.Getter;

@Getter
public enum ChatHistoryMessageTypeEnum {
    USER ("用户" ,"user"),
    AI ("AI" ,"ai");

    private final String name;
    private final String value;

    ChatHistoryMessageTypeEnum(String name, String value) {
        this.name = name;
        this.value = value;
    }

    public static ChatHistoryMessageTypeEnum getEnumByValue(String value) {
        if (ObjectUtil.isEmpty(value)){
            return null;
        }
        for (ChatHistoryMessageTypeEnum chatHistoryMessageTypeEnum : ChatHistoryMessageTypeEnum.values()) {
            if (chatHistoryMessageTypeEnum.value.equals(value)) {
                return chatHistoryMessageTypeEnum;
            }
        }
        return null;
    }
}
