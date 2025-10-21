package glearn.java.automatic;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import glearn.java.automatic.config.AppProperties;
import glearn.java.automatic.service.ScreenshotService;

@SpringBootApplication
@EnableConfigurationProperties(AppProperties.class)
public class AutomaticApplication implements CommandLineRunner {

    private final ScreenshotService screenshotService;

    public AutomaticApplication(ScreenshotService screenshotService) {
        this.screenshotService = screenshotService;
    }

    public static void main(String[] args) {
        SpringApplication.run(AutomaticApplication.class, args);
    }

    @Override
    public void run(String... args) {
        System.out.println("🚀 Starting automatic screenshot workflow...");
        String result = screenshotService.captureScreenshot();
        System.out.println("✅ Screenshot saved at: " + result);
    }
}
