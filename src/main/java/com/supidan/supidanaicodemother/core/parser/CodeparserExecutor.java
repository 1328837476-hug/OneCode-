package com.supidan.supidanaicodemother.core.parser;

import com.supidan.supidanaicodemother.enums.CodeGenTypeEnum;
import com.supidan.supidanaicodemother.exception.BusinessException;
import com.supidan.supidanaicodemother.exception.ErrorCode;

public class CodeparserExecutor {
    private static final HtmlCodeParser HTML_CODE_PARSER = new HtmlCodeParser();

    private static final MultiFileCodeParser MULTI_FILE_CODE_PARSER = new MultiFileCodeParser();

    public static Object executeParser(String codeContent, CodeGenTypeEnum codeGenType) {
      return switch (codeGenType) {
          case HTML -> HTML_CODE_PARSER.parseCode(codeContent);
          case MULTI_FILE -> MULTI_FILE_CODE_PARSER.parseCode(codeContent);
          default -> throw new BusinessException(ErrorCode.SYSTEM_ERROR, "不支持的生成类型"+codeGenType);
      };
    }
}
