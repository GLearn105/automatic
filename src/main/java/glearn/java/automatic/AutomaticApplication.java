package glearn.java.automatic;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import glearn.java.automatic.config.AppProperties;

@SpringBootApplication
@EnableConfigurationProperties(AppProperties.class)
public class AutomaticApplication {

	public static void main(String[] args) {
		SpringApplication.run(AutomaticApplication.class, args);
	}

}
