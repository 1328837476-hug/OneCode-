package com.supidan.supidanaicodemother.entity.dto.app;

import lombok.Data;

import java.io.Serializable;
@Data
public class AppAdminUpdateRequest implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 应用名称
     */
    private String appName;

    /**
     * 应用封面
     */
    private String cover;

    /**
     * 优先级
     */
    private Integer priority;

}
