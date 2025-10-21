package glearn.java.automatic.service;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import glearn.java.automatic.config.AppProperties;

import ru.yandex.qatools.ashot.AShot;
import ru.yandex.qatools.ashot.Screenshot;
import ru.yandex.qatools.ashot.shooting.ShootingStrategies;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.List;

@Service
public class ScreenshotService {

    private static final Logger logger = LoggerFactory.getLogger(ScreenshotService.class);
    private final AppProperties appProperties;
    private WebDriver driver;

    public ScreenshotService(AppProperties appProperties) {
        this.appProperties = appProperties;
    }

    // public void initBrowser() {
    //     WebDriverManager.chromedriver().setup();
    //     ChromeOptions options = new ChromeOptions();
    //     options.addArguments("--headless"); // updated: fallback to classic headless mode
    //     options.addArguments("--window-size=1920,1080");
    //     options.addArguments("--disable-gpu");
    //     options.addArguments("--hide-scrollbars");
    //     options.addArguments("--no-sandbox");
    //     driver = new ChromeDriver(options);
    // }

        public void initBrowser() {
        String browser = appProperties.getBrowser().toLowerCase();
        ChromeOptions chromeOptions = new ChromeOptions();
        chromeOptions.addArguments("--headless", "--window-size=1920,1080", "--disable-gpu", "--no-sandbox");

        switch (browser) {
            case "firefox":
                WebDriverManager.firefoxdriver().setup();
                driver = new FirefoxDriver();
                break;
            case "edge":
                WebDriverManager.edgedriver().setup();
                driver = new EdgeDriver();
                break;
            default:
                WebDriverManager.chromedriver().setup();
                driver = new ChromeDriver(chromeOptions);
                break;
        }
    }


    public void closeBrowser() {
        if (driver != null) {
            driver.quit();
        }
    }

    public void loginToWebsite() throws InterruptedException {
        driver.get(appProperties.getLoginUrl());
        Thread.sleep(2000);

        WebElement usernameInput = driver.findElement(By.id("loginusername"));
        WebElement passwordInput = driver.findElement(By.id("loginpassword"));
        WebElement loginButton = driver.findElement(By.className("loginbutton"));

        usernameInput.sendKeys(appProperties.getUsername());
        passwordInput.sendKeys(appProperties.getPassword());
        loginButton.click();

        Thread.sleep(3000);
    }

    public void expandTreeNodes() {
        try {
            Thread.sleep(2000);
            JavascriptExecutor js = (JavascriptExecutor) driver;
            js.executeScript("window.scrollTo(0, document.body.scrollHeight)");
            Thread.sleep(3000);

            boolean hasExpanded = true;
            int maxRetries = 10;

            while (hasExpanded && maxRetries-- > 0) {
                hasExpanded = false;
                List<WebElement> toggles = driver.findElements(By.cssSelector("span.treenodeicon > img"));
                for (WebElement toggle : toggles) {
                    String src = toggle.getAttribute("src");
                    if (src != null && src.contains("plus")) {
                        try {
                            logger.info("[INFO] Expanding node with src: {}", src);
                            ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", toggle);
                            Thread.sleep(500);
                            ((JavascriptExecutor) driver).executeScript("arguments[0].dispatchEvent(new MouseEvent('click', {bubbles:true}));", toggle);
                            Thread.sleep(3000);
                            hasExpanded = true;
                        } catch (Exception e) {
                            logger.warn("[WARN] Could not expand a node", e);
                        }
                    }
                }
            }

        } catch (Exception e) {
            logger.error("[ERROR] Failed to expand tree nodes", e);
        }
    }

    public String captureFullPageScreenshot() {
        logger.info("[DEBUG] Capturing full page screenshot using AShot");
        try {
            Screenshot screenshot = new AShot()
                .shootingStrategy(ShootingStrategies.viewportPasting(1000))
                .takeScreenshot(driver);

            String outputFolder = appProperties.getOutputFolder();
            Files.createDirectories(Path.of(outputFolder));
            String outputPath = outputFolder + "/screenshot_scroll_" + System.currentTimeMillis() + ".png";

            ImageIO.write(screenshot.getImage(), "PNG", new File(outputPath));
            return outputPath;
        } catch (Exception e) {
            logger.error("[ERROR] Failed to capture full page screenshot with scroll", e);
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
            Thread.sleep(3000);
            expandTreeNodes();
            return captureFullPageScreenshot();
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