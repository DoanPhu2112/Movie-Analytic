package com.personal.webscrape;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class WebscrapeApplication {

    public static void main(String[] args) {

        SpringApplication.run(WebscrapeApplication.class, args);
    }

}
