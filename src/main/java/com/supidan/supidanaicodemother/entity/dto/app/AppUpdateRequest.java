package com.supidan.supidanaicodemother.entity.dto.app;

import lombok.Data;

import java.io.Serializable;
@Data
public class AppUpdateRequest implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 应用ID
     */
    private Long id;

    /**
     * 应用名称
     */
    private String appname;
}
