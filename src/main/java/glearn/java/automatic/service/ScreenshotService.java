package glearn.java.automatic.service;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.By;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import glearn.java.automatic.config.AppProperties;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

@Service
public class ScreenshotService {

    private static final Logger logger = LoggerFactory.getLogger(ScreenshotService.class);
    private final AppProperties appProperties;
    private WebDriver driver;

    public ScreenshotService(AppProperties appProperties) {
        this.appProperties = appProperties;
    }

    public void initBrowser() {
        WebDriverManager.chromedriver().setup();
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--headless=new");
        options.addArguments("--window-size=1920,1080");
        options.addArguments("--disable-gpu");
        options.addArguments("--hide-scrollbars");
        options.addArguments("--no-sandbox");
        driver = new ChromeDriver(options);
    }

    public void closeBrowser() {
        if (driver != null) {
            driver.quit();
        }
    }

    public void loginToWebsite() throws InterruptedException {
        driver.get(appProperties.getLoginUrl());
        Thread.sleep(2000);

        // Updated to match HTML structure from PRTG login page
        WebElement usernameInput = driver.findElement(By.id("loginusername"));
        WebElement passwordInput = driver.findElement(By.id("loginpassword"));
        WebElement loginButton = driver.findElement(By.className("loginbutton"));

        usernameInput.sendKeys(appProperties.getUsername());
        passwordInput.sendKeys(appProperties.getPassword());
        loginButton.click();

        Thread.sleep(3000);
    }

    public String captureScreenshotFromCurrentPage() {
        logger.info("[DEBUG] Capturing screenshot of current browser state");

        try {
            File src = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
            BufferedImage image = ImageIO.read(src);

            String outputFolder = appProperties.getOutputFolder();
            Files.createDirectories(Path.of(outputFolder));
            String outputPath = outputFolder + "/screenshot_" + System.currentTimeMillis() + ".png";

            ImageIO.write(image, "png", new File(outputPath));
            return outputPath;

        } catch (Exception e) {
            logger.error("[ERROR] Failed to capture screenshot", e);
            return "Error: " + e.getMessage();
        }
    }

    public String captureScreenshot(String url) {
        logger.info("[DEBUG] Taking screenshot of URL: {}", url);
        initBrowser();
        try {
            loginToWebsite();
            String decodedUrl = URLDecoder.decode(url, StandardCharsets.UTF_8);
            driver.get(decodedUrl);
            Thread.sleep(2000);
            return captureScreenshotFromCurrentPage();
        } catch (Exception e) {
            logger.error("[ERROR] Failed to load page", e);
            return "Error: " + e.getMessage();
        } finally {
            closeBrowser();
        }
    }

    public String captureScreenshot() {
        return captureScreenshot(appProperties.getTargetUrl());
    }
}