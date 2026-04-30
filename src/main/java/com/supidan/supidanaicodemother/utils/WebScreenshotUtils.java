package com.supidan.supidanaicodemother.utils;

import cn.hutool.core.img.ImgUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.RandomUtil;
import cn.hutool.core.util.StrUtil;
import com.supidan.supidanaicodemother.exception.BusinessException;
import com.supidan.supidanaicodemother.exception.ErrorCode;
import io.github.bonigarcia.wdm.WebDriverManager;
import jakarta.annotation.PreDestroy;
import jdk.jshell.tool.JavaShellToolBuilder;
import lombok.extern.slf4j.Slf4j;
import org.apache.tomcat.Jar;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.io.File;
import java.time.Duration;
import java.util.UUID;

@Slf4j
public class WebScreenshotUtils {

    private static final ThreadLocal<WebDriver> driverThreadLocal = new ThreadLocal<>();

    private static final WebDriver webDriver;

    private static WebDriver getWebDriver() {
        WebDriver driver = driverThreadLocal.get();
        if (driver == null) {
            driver = initChromeDriver();
            driverThreadLocal.set(driver);
        }
        return driver;
    }

    /**
     * 初始化 Chrome 浏览器驱动（使用默认窗口大小）
     */
    private static WebDriver initChromeDriver() {
        final int DEFAULT_WIDTH = 1600;
        final int DEFAULT_HEIGHT = 900;
        return initChromeDriver(DEFAULT_WIDTH, DEFAULT_HEIGHT);
    }

    static {
        final int DEFAULT_WIDTH = 1600;
        final int DEFAULT_HEIGHT = 900;
        webDriver = initChromeDriver(DEFAULT_WIDTH, DEFAULT_HEIGHT);
    }

    @PreDestroy
    public void destroy() {
        webDriver.quit();
    }

    /**
     * 初始化 Chrome 浏览器驱动
     */
    private static WebDriver initChromeDriver(int width, int height) {
        try {
            // 自动管理 ChromeDriver
            WebDriverManager.chromedriver().setup();
            // 配置 Chrome 选项
            ChromeOptions options = new ChromeOptions();
            // 无头模式
            options.addArguments("--headless");
            // 禁用GPU（在某些环境下避免问题）
            options.addArguments("--disable-gpu");
            // 禁用沙盒模式（Docker环境需要）
            options.addArguments("--no-sandbox");
            // 禁用开发者shm使用
            options.addArguments("--disable-dev-shm-usage");
            // 设置窗口大小
            options.addArguments(String.format("--window-size=%d,%d", width, height));
            // 禁用扩展
            options.addArguments("--disable-extensions");
            // 设置用户代理
            options.addArguments("--user-agent=Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/91.0.4472.124 Safari/537.36");
            // 创建驱动
            WebDriver driver = new ChromeDriver(options);
            // 设置页面加载超时
            driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(30));
            // 设置隐式等待
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
            return driver;
        } catch (Exception e) {
            log.error("初始化 Chrome 浏览器失败", e);
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "初始化 Chrome 浏览器失败");
        }

    }
    /**
     * 保存图片到文件
     */
    private static void saveImage(byte[] imageBytes, String imagePath) {
        try {
            FileUtil.writeBytes(imageBytes, imagePath);
        } catch (Exception e) {
            log.error("保存图片失败: {}", imagePath, e);
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "保存图片失败");
        }
    }
    /**
     * 压缩图片
     */
    private static void compressImage(String originalImagePath, String compressedImagePath) {
        // 压缩图片质量（0.1 = 10% 质量）
        final float COMPRESSION_QUALITY = 0.3f;
        try {
            ImgUtil.compress(
                    FileUtil.file(originalImagePath),
                    FileUtil.file(compressedImagePath),
                    COMPRESSION_QUALITY
            );
        } catch (Exception e) {
            log.error("压缩图片失败: {} -> {}", originalImagePath, compressedImagePath, e);
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "压缩图片失败");
        }
    }
    /**
     * 截取网页截图
     */
    private static void waitForPageLoad(WebDriver driver){
        try{
            // 等待页面加载完成
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(30));
            // 等待页面加载完成
            wait.until(WebDriver->((JavascriptExecutor) webDriver).executeScript("return document.readyState")
                    .equals("complete"));
            //额外等待一段时间，确保动态内容加载完成
            Thread.sleep(2000);
            log.info("页面加载完成");
        }
        catch (Exception e){
            log.error("等待页面加载失败", e);
        }
    }
    public static String savaWebPageScreenshot(String webUrl){
        if (StrUtil.isBlank(webUrl)){
            log.error("网页webUrl 不能为空");
            return null;
        }
        try{
            //创建临时目录
            String rootPath = System.getProperty("user.dir") + File.separator + "temp" + File.separator + "screenshot"+File.separator+ UUID.randomUUID().toString().substring(0,8);
            FileUtil.mkdir(rootPath);
            //图片后缀
            final String IMAGE_SUFFIX = ".png";
            //原始截图文件路径
            String imageSavePath = rootPath + File.separator + RandomUtil.randomNumbers(5) + IMAGE_SUFFIX;
            //访问页面
            webDriver.get(webUrl);
            //等待页面加载完成
            waitForPageLoad(webDriver);
            //截图
            byte[] screenshotBytes = ((TakesScreenshot) webDriver).getScreenshotAs(OutputType.BYTES);
            //保存图片
            saveImage(screenshotBytes, imageSavePath);
            log.info("原始截图保存成功: {}", imageSavePath);
            //压缩图片
            final String COMPRESSION_SUFFIX = "_compressed.jpg";
            String compressedImagePath = rootPath + File.separator + RandomUtil.randomNumbers(5) + COMPRESSION_SUFFIX;
            compressImage(imageSavePath, compressedImagePath);
            log.info("压缩图片保存成功: {}", compressedImagePath);
            //删除原始图片，只保留压缩图片
            FileUtil.del(imageSavePath);
            return compressedImagePath;
        }
        catch (Exception e){
            log.error("保存网页截图失败",webUrl, e);
            return null;
        }
    }

    /**
     * 清理过期的临时截图文件（超过7天的文件）
     */
    public static void cleanupTempFiles() {
        try {
            String tempPath = System.getProperty("user.dir") + File.separator + "temp" + File.separator + "screenshot";
            File tempDir = new File(tempPath);

            if (!tempDir.exists()) {
                log.info("临时目录不存在，无需清理: {}", tempPath);
                return;
            }

            // 获取当前时间戳
            long currentTime = System.currentTimeMillis();
            // 7天的毫秒数
            long sevenDaysInMillis = 7 * 24 * 60 * 60 * 1000L;

            File[] files = tempDir.listFiles();
            if (files == null || files.length == 0) {
                log.info("临时目录为空，无需清理");
                return;
            }

            int deletedCount = 0;
            for (File file : files) {
                if (file.isDirectory()) {
                    // 检查目录的修改时间
                    long lastModified = file.lastModified();
                    if (currentTime - lastModified > sevenDaysInMillis) {
                        // 删除超过7天的目录及其内容
                        FileUtil.del(file);
                        deletedCount++;
                        log.info("删除过期临时目录: {}", file.getAbsolutePath());
                    }
                }
            }

            log.info("临时文件清理完成，共删除 {} 个过期目录", deletedCount);
        } catch (Exception e) {
            log.error("清理临时文件失败", e);
        }
    }


}
