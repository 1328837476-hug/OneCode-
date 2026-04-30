package com.supidan.supidanaicodemother.ai;


import cn.hutool.json.JSONUtil;
import com.github.benmanes.caffeine.cache.Caffeine;
import com.supidan.supidanaicodemother.ai.message.AiResponseMessage;
import com.supidan.supidanaicodemother.ai.message.ToolExecutedMessage;
import com.supidan.supidanaicodemother.ai.message.ToolRequestMessage;
import com.supidan.supidanaicodemother.ai.model.HtmlCodeResult;
import com.supidan.supidanaicodemother.ai.model.MultiFileCodeResult;
import com.supidan.supidanaicodemother.core.parser.CodeparserExecutor;
import com.supidan.supidanaicodemother.core.saver.CodeFileSaverExecutor;
import com.supidan.supidanaicodemother.enums.CodeGenTypeEnum;
import com.supidan.supidanaicodemother.exception.BusinessException;
import com.supidan.supidanaicodemother.exception.ErrorCode;
import dev.langchain4j.model.chat.response.ChatResponse;
import dev.langchain4j.service.TokenStream;
import dev.langchain4j.service.tool.ToolExecution;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import com.github.benmanes.caffeine.cache.Cache;
import org.springdoc.core.properties.SpringDocConfigProperties;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.View;
import reactor.core.publisher.Flux;

import java.io.File;
import java.time.Duration;

@Slf4j
@Service
public class AiCodeGeneratorFacade {
    @Resource
    private AiCodenGeneratorService aiCodeGeneratorService;
    @Autowired
    private View error;

    private Flux<String> processTokenStream(TokenStream tokenStream){
        return Flux.create(sink -> {
            tokenStream.onPartialResponse((String partialResponse) ->{
                AiResponseMessage aiResponseMessage = new AiResponseMessage(partialResponse);
                sink.next(JSONUtil.toJsonStr(aiResponseMessage));
            })
                    .onPartialToolExecutionRequest((index, toolExecutionRequest) ->{
                        ToolRequestMessage toolRequestMessage = new ToolRequestMessage(toolExecutionRequest);
                        sink.next(JSONUtil.toJsonStr(toolRequestMessage));
                    })
                    .onToolExecuted((ToolExecution toolExecution)->{
                        ToolExecutedMessage toolExecutedMessage = new ToolExecutedMessage(toolExecution);
                        sink.next(JSONUtil.toJsonStr(toolExecutedMessage));
                    })
                    .onCompleteResponse((ChatResponse chatResponse) ->{
                        sink.complete();
                    })
                    .onError((Throwable error) ->{
                        error.printStackTrace();
                        sink.error(error);
                    })
                    .start();
        });
    }




    /**
     * 处理代码流，实时收集代码块并保存
     * @param codeStream
     * @param codeGenType
     * @return
     */
    private Flux<String> processCodeStream(Flux<String> codeStream,CodeGenTypeEnum codeGenType,Long appId){
        StringBuilder codeBuilder = new StringBuilder();
        return codeStream
                .doOnNext(chunk ->{
                    //实时收集代码块
                    codeBuilder.append(chunk);
                })
                .doOnComplete(() ->{
                    //流式返回完成后保存代码
                    try {
                      String  completeCode = codeBuilder.toString();
                      Object parsedResult = CodeparserExecutor.executeParser(completeCode,codeGenType);
                      File saveDir = CodeFileSaverExecutor.executeSaver(parsedResult,codeGenType,appId);
                      log.info("保存代码完成，保存路径为："+ saveDir.getAbsolutePath());
                  }
                    catch (Exception e){
                        log.error("保存代码时出错", e.getMessage());
                    }

                });
    }
    /**
     * 根据用户消息生成代码并保存
     * @param userMessage
     * @param codeGenType
     * @return
     */
    public File generateAndSaveCode(String userMessage, CodeGenTypeEnum codeGenType, Long appId) {
        if (codeGenType == null){
            throw  new BusinessException(ErrorCode.SYSTEM_ERROR,"生成类型为空");
        }
        return switch (codeGenType){
            case HTML -> {
                HtmlCodeResult result = aiCodeGeneratorService.generateHtmlCode(userMessage);
                yield CodeFileSaverExecutor.executeSaver(result, CodeGenTypeEnum.HTML, appId);
            }
            case MULTI_FILE -> {
                MultiFileCodeResult result = aiCodeGeneratorService.generateMultiFileCode(userMessage);
                yield CodeFileSaverExecutor.executeSaver(result, CodeGenTypeEnum.MULTI_FILE, appId);
            }
            default -> {
                String errorMessage="不支持的生成类型"+codeGenType.getValue();
                throw new BusinessException(ErrorCode.SYSTEM_ERROR, errorMessage);
            }
        };
    }
    /**
     * 根据用户消息生成代码并保存(流式)
     * @param userMessage
     * @param codeGenType
     * @return
     */
    public  Flux<String> generateAndSaveCodeStream(String userMessage, CodeGenTypeEnum codeGenType, Long appId){
        if (codeGenType == null){
            throw  new BusinessException(ErrorCode.SYSTEM_ERROR,"生成类型为空");
        }
        return switch (codeGenType){
            case HTML -> {
                Flux<String> result = aiCodeGeneratorService.generateHtmlCodeStream(userMessage);
                yield processCodeStream(result, CodeGenTypeEnum.HTML, appId);
            }
            case MULTI_FILE -> {
                Flux<String> result = aiCodeGeneratorService.generateMultiFileCodeStream(userMessage);
                yield processCodeStream(result, CodeGenTypeEnum.MULTI_FILE, appId);
            }
            case VUE_PROJECT -> {
                Flux<String> result = aiCodeGeneratorService.generateVueProjectCodeStream(appId,userMessage);
                yield processCodeStream(result, CodeGenTypeEnum.VUE_PROJECT, appId);
            }
            default -> {
                String errorMessage="不支持的生成类型"+codeGenType.getValue();
                throw new BusinessException(ErrorCode.SYSTEM_ERROR, errorMessage);
            }
        };
    }


//
//    /**
//     * 根据用户消息生成Html并保存
//     * @param userMessage
//     * @return
//     */
//    private Flux<String> generateAndSaveHtmlCode(String userMessage) {
//        Flux<String> result = aiCodeGeneratorService.generateHtmlCodeStream(userMessage);
//        //当流式返回生成代码完成后，再保存代码
//        StringBuilder codeBuilder = new StringBuilder();
//        return result
//                .doOnNext(chunk ->{
//                    //实时收集代码块
//                    codeBuilder.append(chunk);
//                        }
//                )
//                .doOnComplete(() ->{
//                    //流式返回完成后保存代码
//                    try {
//                        String completeHtmlCode = codeBuilder.toString();
//                        HtmlCodeResult htmlCodeResult = CodeParser.parseHtmlCode(completeHtmlCode);
//                        //保存代码
//                        File saveDir = CodeFileSaver.saveHtmlCodeResult(htmlCodeResult);
//                        log.info("保存代码完成，保存目录：{}", saveDir.getAbsolutePath());
//                    } catch (Exception e) {
//                        log.error("保存代码时出错", e.getMessage());
//                    }
//                });
//    }
//
//    /**
//     * 根据用户消息生成多文件代码并保存
//     * @param userMessage
//     * @return
//     */
//    private Flux<String> generateAndSaveMultiFileCode(String userMessage) {
//        Flux<String> result = aiCodeGeneratorService.generateMultiFileCodeStream(userMessage);
//        //当流式返回生成代码完成后，再保存代码
//        StringBuilder codeBuilder = new StringBuilder();
//        return result
//                .doOnNext(chunk ->{
//                    //实时收集代码块
//                    codeBuilder.append(chunk);
//                })
//                .doOnComplete(() ->{
//                    //流式返回完成后保存代码
//                    try {
//                        String completeCode = codeBuilder.toString();
//                        MultiFileCodeResult multiFileCodeResult = CodeParser.parseMultiFileCode(completeCode);
//                        //保存代码
//                        File saveDir = CodeFileSaver.saveMultiFileCodeResult(multiFileCodeResult);
//                        log.info("保存代码完成，保存目录：{}", saveDir.getAbsolutePath());
//                    } catch (Exception e) {
//                        log.error("保存代码时出错", e.getMessage());
//                    }
//                });
//    }
//
//    /**
//     * 统一入口：根据类型生成并保存代码(流式)
//      * @param userMessage 用户消息
//     * @param codeGenType 生成类型
//     * @return
//     */
//    public Flux<String> generateAndSaveCodeStream(String userMessage, CodeGenTypeEnum codeGenType) {
//        if (codeGenType == null){
//            throw  new BusinessException(ErrorCode.SYSTEM_ERROR,"生成类型为空");
//        }
//        return switch (codeGenType){
//            case HTML -> generateAndSaveHtmlCode(userMessage);
//            case MULTI_FILE -> generateAndSaveMultiFileCode(userMessage);
//            default -> {
//                String errorMessage="不支持的生成类型"+codeGenType.getValue();
//                throw new BusinessException(ErrorCode.SYSTEM_ERROR, errorMessage);
//            }
//        };
//    }
}
