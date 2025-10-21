package glearn.java.automatic.controller;

import glearn.java.automatic.config.AppProperties;
import glearn.java.automatic.service.ScreenshotService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/screenshot")
public class ScreenshotController {

    private final ScreenshotService screenshotService;
    private final AppProperties appProperties;

    public ScreenshotController(ScreenshotService screenshotService, AppProperties appProperties) {
        this.screenshotService = screenshotService;
        this.appProperties = appProperties;
    }

    @GetMapping
    public String capture(@RequestParam String url) {
        return screenshotService.captureScreenshot(url);
    }

    @GetMapping("/default")
    public String captureDefault() {
        return screenshotService.captureScreenshot();
    }

    @GetMapping("/custom")
    public String captureCustom() {
        String url = "https://prtg.datacomm.co.id/group.htm?id=0&tabid=1";
        return screenshotService.captureScreenshot(url);
    }

    @GetMapping("/from-browser")
    public String captureFromCurrentPage() throws InterruptedException {
        screenshotService.initBrowser();
        try {
            screenshotService.loginToWebsite();
            return screenshotService.captureScreenshot(appProperties.getTargetUrl());
        } finally {
            screenshotService.closeBrowser();
        }
    }
}