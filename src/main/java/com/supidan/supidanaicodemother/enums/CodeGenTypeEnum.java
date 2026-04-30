package com.supidan.supidanaicodemother.enums;

import org.apache.commons.lang3.ObjectUtils;

public enum CodeGenTypeEnum {
    HTML("原生 HTML 模式","html"),
    MULTI_FILE("原生多文件模式","multi_file"),
    VUE_PROJECT("Vue 工程模式", "vue_project");

    private final String text;
    private final String value;

    CodeGenTypeEnum(String text, String value) {
        this.text = text;
        this.value = value;
    }

    /**
     * 根据 value 获取枚举
     *
     * @param value
     * @return
     */
    public static CodeGenTypeEnum getTypeEnumByValue(String value) {
        if (ObjectUtils.isEmpty(value)) {
            return null;
        }
        for (CodeGenTypeEnum anEnum : CodeGenTypeEnum.values()){
            if (anEnum.value.equals(value)) {
                return anEnum;
            }
        }
        return  null;
    }
    public String getText() {
        return text;
    }
    public String getValue() {
        return value;
    }
}
