package com.supidan.supidanaicodemother;

import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import com.supidan.supidanaicodemother.utils.WebScreenshotUtils;
@Slf4j
@SpringBootTest
public class WebScreenshotUtilsTest {

    @Test
    void saveWebPageScreenshot() {
        String testUrl = "https://www.codefather.cn";
        String webPageScreenshot = WebScreenshotUtils.savaWebPageScreenshot(testUrl);
        Assertions.assertNotNull(webPageScreenshot);
    }
}
