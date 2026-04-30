package com.supidan.supidanaicodemother.core.parser;

/**
 * 代码解析器接口
 *
 * @author supid
 * @param <T> the type of the result
 */
public interface CodeParser<T> {
    /**
     * Parse the given code content and return the result.
     *
     * @param codeContent 原始代码内容
     * @return 解析结果
     */
    T parseCode(String codeContent);
}
