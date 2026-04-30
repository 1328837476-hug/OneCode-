package com.supidan.supidanaicodemother.ai;

import com.supidan.supidanaicodemother.ai.model.HtmlCodeResult;
import com.supidan.supidanaicodemother.ai.model.MultiFileCodeResult;
import dev.langchain4j.service.MemoryId;
import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import reactor.core.publisher.Flux;

public interface AiCodenGeneratorService {
    /**
     * 生成HTML代码
     *
     * @param userMessage The user message containing the description or requirements for the HTML code.
     * @return The generated HTML code as a String.
     */
    @SystemMessage(fromResource = "prompt/Coden-html-system-prompt.txt")
    HtmlCodeResult generateHtmlCode(String userMessage);

    /**
     * 生成多文件代码
     *
     * @param userMessage The user message containing the description or requirements for the code.
     * @return The generated code as a String.
     */
    @SystemMessage(fromResource = "prompt/Coden-multi-file-system-prompt.txt")
    MultiFileCodeResult generateMultiFileCode(String userMessage);

    /**
     * 生成HTML代码（流式）
     *
     * @param userMessage The user message containing the description or requirements for the HTML code.
     * @return The generated HTML code as a String.
     */
    @SystemMessage(fromResource = "prompt/Coden-html-system-prompt.txt")
    Flux<String> generateHtmlCodeStream(String userMessage);

    /**
     * 生成多文件代码（流式）
     *
     * @param userMessage The user message containing the description or requirements for the code.
     * @return The generated code as a String.
     */
    @SystemMessage(fromResource = "prompt/Coden-multi-file-system-prompt.txt")
    Flux<String> generateMultiFileCodeStream(String userMessage);

    @SystemMessage()
    Flux<String> generateVueProjectCodeStream(@MemoryId long appId,@UserMessage String userMessage);
}
