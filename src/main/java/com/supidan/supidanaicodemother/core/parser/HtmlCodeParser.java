package com.supidan.supidanaicodemother.core.parser;

import com.supidan.supidanaicodemother.ai.model.HtmlCodeResult;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class HtmlCodeParser implements CodeParser<HtmlCodeResult> {
    private  static final Pattern HTML_CODE_PATTERN = Pattern.compile("```html\\s*\\n([\\s\\S]*?)```",Pattern.CASE_INSENSITIVE);
    @Override
    public HtmlCodeResult parseCode(String codeContent) {
        HtmlCodeResult result = new HtmlCodeResult();
        // 提取HTML代码
        String htmlCode = extractHtmlCode(codeContent);
        if (htmlCode != null&&!htmlCode.trim().isEmpty()) {
            //如果没有找到代码块，将整个内容作为HTML
            result.setHtmlCode(htmlCode.trim());
        }
        else {
            result.setHtmlCode(codeContent.trim());
        }
        return result;
    }

    /**
     * 提取HTML代码
     *
     * @param codeContent 代码内容
     * @return HTML代码
     */
    private String extractHtmlCode(String codeContent) {
        Matcher matcher = HTML_CODE_PATTERN.matcher(codeContent);
        if (matcher.find()) {
            return matcher.group(1);
        }
        return null;
    }
}
