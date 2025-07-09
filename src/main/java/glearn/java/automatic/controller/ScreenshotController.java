package glearn.java.automatic.controller;

import glearn.java.automatic.service.ScreenshotService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/screenshot")
public class ScreenshotController {

    private final ScreenshotService screenshotService;

    public ScreenshotController(ScreenshotService screenshotService) {
        this.screenshotService = screenshotService;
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
    public String captureFromCurrentPage() {
        screenshotService.initBrowser();
        try {
            return screenshotService.captureScreenshotFromCurrentPage();
        } finally {
            screenshotService.closeBrowser();
        }
    }
}