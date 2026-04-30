package com.supidan.supidanaicodemother;

import com.supidan.supidanaicodemother.ai.AiCodenGeneratorService;
import com.supidan.supidanaicodemother.ai.model.HtmlCodeResult;
import com.supidan.supidanaicodemother.ai.model.MultiFileCodeResult;
import jakarta.annotation.Resource;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class SupidanAiCodeMotherBackendApplicationTests {
    @Resource
    private AiCodenGeneratorService aiCodenGeneratorService;

    @Test
    void contextLoads() {
    }
    @Test
    void generateHtmlCode() {
        HtmlCodeResult result = aiCodenGeneratorService.generateHtmlCode("做个程序员鱼皮的工作记录小工具");
        Assertions.assertNotNull(result);
    }

    @Test
    void generateMultiFileCode() {
        MultiFileCodeResult multiFileCode = aiCodenGeneratorService.generateMultiFileCode("做个程序员鱼皮的留言板");
        Assertions.assertNotNull(multiFileCode);
    }

}
