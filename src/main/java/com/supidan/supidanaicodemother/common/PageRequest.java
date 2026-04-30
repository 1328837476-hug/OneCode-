package com.supidan.supidanaicodemother.common;

import lombok.Data;

@Data
public class PageRequest {
    /**
     * 页码
     */
    private int pageNum;
    /**
     * 页面大小
     */
    private int pageSize;
    /**
     * 排序字段
     */
    private String sortField;
    /**
     * 排序顺序（默认：升序）
     */
    private String sortOrder="descend";
}
