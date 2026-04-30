package com.supidan.supidanaicodemother.core.saver;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import com.supidan.supidanaicodemother.constant.AppConstant;
import com.supidan.supidanaicodemother.enums.CodeGenTypeEnum;
import com.supidan.supidanaicodemother.exception.BusinessException;
import com.supidan.supidanaicodemother.exception.ErrorCode;

import java.io.File;
import java.nio.charset.StandardCharsets;


/**
 * 代码文件保存器模板类
 */
public abstract  class CodeFileSaverTemplate<T> {
    //文件保存根目录
    // 文件保存根目录
    protected static final String FILE_SAVE_ROOT_DIR = AppConstant.CODE_OUTPUT_ROOT_DIR;


    /**
     * 保存代码
     * @param result
     * @return
     */
    public final File saveCode(T result ,Long appId){
        //1.验证输入
        validateInput(result);
        //2.构建唯一目录
        String baseDirPath = buildUniqueDir(appId);
        //3.保存文件
        saveFiles(result, baseDirPath);
        //4.返回目录文件对象
        return new File(baseDirPath);
    }
    /**
     * 验证输入
     * @param result
     */
    protected void validateInput(T result) {
        if (result == null) {
            throw new BusinessException(ErrorCode.SYSTEM_ERROR,"代码结果不能为空");
        }
    }
    /**
     * 构建唯一目录
     * @return
     */
    protected final String buildUniqueDir(Long appId) {
        if (appId == null){
            throw new BusinessException(ErrorCode.SYSTEM_ERROR,"应用ID不能为空");
        }
      String codeType = getCodeType().getValue();
      String uniqueDirName = StrUtil.format("{}/{}", codeType, appId);
      String dirPath = FILE_SAVE_ROOT_DIR + File.separator + uniqueDirName;
      FileUtil.mkdir(dirPath);
      return dirPath;
    }
    /**
     * 将内容写入文件
     * @param baseDirPath
     * @param fileName
     * @param content
     */
    protected final void writeToFile(String baseDirPath, String fileName, String content) {
       if (StrUtil.isNotBlank(content)){
           String filePath = baseDirPath + File.separator + fileName;
           FileUtil.writeString(content, filePath, StandardCharsets.UTF_8);
       }
    }
    /**
     * 获取代码类型
     * @return
     */
    protected  abstract CodeGenTypeEnum getCodeType();

    /**
     * 验证输入
     * @param result
     */
    protected abstract void saveFiles(T result, String baseDirPath);
}
