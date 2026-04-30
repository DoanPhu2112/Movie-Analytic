package com.personal.webscrape.controller.write;

import com.personal.webscrape.service.ScrapeJob;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Controller
@AllArgsConstructor
@RequestMapping(value = "/scrape")
public class ScrapeController {
    private final ScrapeJob scrapeJob;

    @PostMapping("")
    public String triggerScrape() {
        scrapeJob.scrapeHandler();
        return "Scrape job triggered successfully.";
    }
}
