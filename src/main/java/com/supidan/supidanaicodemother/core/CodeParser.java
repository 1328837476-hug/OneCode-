package com.supidan.supidanaicodemother.core;

import com.supidan.supidanaicodemother.ai.model.HtmlCodeResult;
import com.supidan.supidanaicodemother.ai.model.MultiFileCodeResult;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 代码解析器
 * 提供静态方法解析不同类型的代码内容
 * @author supidan
 * @date 2023/07/07
 */
public class CodeParser {
    private static final Pattern HTML_CODE_PATTERN = Pattern.compile("```html\\s*\\n([\\s\\S]*?)```",Pattern.CASE_INSENSITIVE);
    private static final Pattern CSS_CODE_PATTERN = Pattern.compile("```css\\s*\\n([\\s\\S]*?)```", Pattern.CASE_INSENSITIVE);
    private static final Pattern JS_CODE_PATTERN = Pattern.compile("```js\\s*\\n([\\s\\S]*?)```",Pattern.CASE_INSENSITIVE);

    /**
     * 解析HTML代码
     * @param codecontent
     * @return
     */
    public static HtmlCodeResult parseHtmlCode(String codecontent) {
        HtmlCodeResult result = new HtmlCodeResult();
        String htmlCode = extractHtmlCode(codecontent);
        if (htmlCode != null&&htmlCode.trim().isEmpty()){
            result.setHtmlCode(htmlCode.trim());
        }else {
            //如果没有找到代码，将整个内容作为HTML
            result.setHtmlCode(codecontent.trim());
        }
        return result;
    }
    /**
     * 解析多文件代码
     * @param codecontent
     * @return
     */
    public static MultiFileCodeResult parseMultiFileCode(String codecontent) {
        MultiFileCodeResult result = new MultiFileCodeResult();
        // 提取各类代码
        String htmlCode = extractCodeByPattern(codecontent, HTML_CODE_PATTERN);
        String cssCode =  extractCodeByPattern(codecontent, CSS_CODE_PATTERN);
        String jsCode =  extractCodeByPattern(codecontent, JS_CODE_PATTERN);
       //设置HTML代码
        if(htmlCode != null && !htmlCode.trim().isEmpty()){
            result.setHtmlCode(htmlCode.trim());
        }
       //设置CSS代码
        if (cssCode != null && !cssCode.trim().isEmpty()){
            result.setCssCode(cssCode.trim());
        }
       //设置JS代码
        if (jsCode != null && !jsCode.trim().isEmpty()){
            result.setJsCode(jsCode.trim());
        }
        return result;
    }
    /**
     * 提取HTML代码
     * @param codecontent
     * @return
     */
    private static String extractHtmlCode(String codecontent) {
        Matcher matcher = HTML_CODE_PATTERN.matcher(codecontent);
        if(matcher.find()){
            return matcher.group(1);
        }
        return null;
    }
    /**
     * 根据正则表达式提取代码
     * @param codecontent
     * @param pattern
     * @return
     */
    private static String extractCodeByPattern(String codecontent, Pattern pattern) {
        Matcher matcher = pattern.matcher(codecontent);
        if(matcher.find()){
            return matcher.group(1);
        }
        return null;
    }
}
