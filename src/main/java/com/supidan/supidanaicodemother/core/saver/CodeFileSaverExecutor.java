package com.supidan.supidanaicodemother.core.saver;

import com.supidan.supidanaicodemother.ai.model.HtmlCodeResult;
import com.supidan.supidanaicodemother.ai.model.MultiFileCodeResult;
import com.supidan.supidanaicodemother.enums.CodeGenTypeEnum;
import com.supidan.supidanaicodemother.exception.BusinessException;
import com.supidan.supidanaicodemother.exception.ErrorCode;

import java.io.File;

/**
 * @author supid
 *代码文件保存执行类
 * 根据代码类型执行相应的保存逻辑
 */
public class CodeFileSaverExecutor {
    private static final HtmlCodeFileSaverTemplate htmlCodeFileSaver = new HtmlCodeFileSaverTemplate();

    private static final MultiFileCodeFileSaverTemplate multiFileCodeFileSaver = new MultiFileCodeFileSaverTemplate();

    /**
     * 根据代码类型执行相应的保存逻辑
     * @param codeResult 代码结果
     * @param codeGenType 代码生成类型
     * @return 保存的目录
     */
    public static File executeSaver(Object codeResult, CodeGenTypeEnum codeGenType, Long appId) {
        return switch (codeGenType){
            case HTML -> htmlCodeFileSaver.saveCode((HtmlCodeResult) codeResult, appId);
            case MULTI_FILE -> multiFileCodeFileSaver.saveCode((MultiFileCodeResult) codeResult, appId);
            default -> throw new BusinessException(ErrorCode.SYSTEM_ERROR, "不支持的生成类型: " + codeGenType);
        };
    }
}
