package com.supidan.supidanaicodemother.core.saver;

import cn.hutool.core.util.StrUtil;
import com.supidan.supidanaicodemother.ai.model.MultiFileCodeResult;
import com.supidan.supidanaicodemother.enums.CodeGenTypeEnum;
import com.supidan.supidanaicodemother.exception.BusinessException;
import com.supidan.supidanaicodemother.exception.ErrorCode;

public class MultiFileCodeFileSaverTemplate extends CodeFileSaverTemplate<MultiFileCodeResult>{

    @Override
    protected CodeGenTypeEnum getCodeType() {
        return CodeGenTypeEnum.MULTI_FILE;
    }

    @Override
    protected void saveFiles(MultiFileCodeResult result, String baseDirPath) {
        //保存HTML文件
        writeToFile(baseDirPath, "index.html", result.getHtmlCode());
        //保存CSS文件
        writeToFile(baseDirPath, "styles.css", result.getCssCode());
        //保存JS文件
        writeToFile(baseDirPath, "script.js", result.getJsCode());
    }
    @Override
    protected void validateInput(MultiFileCodeResult result) {
        super.validateInput(result);
        if (StrUtil.isBlank(result.getHtmlCode())){
            throw new BusinessException(ErrorCode.SYSTEM_ERROR,"代码结果不能为空");
        }
    }
}
