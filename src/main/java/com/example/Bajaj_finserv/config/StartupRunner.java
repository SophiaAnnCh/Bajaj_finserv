package com.example.Bajaj_finserv.config;

import com.example.Bajaj_finserv.service.WebhookService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class StartupRunner implements CommandLineRunner {
    
    private static final Logger logger = LoggerFactory.getLogger(StartupRunner.class);
    private final WebhookService webhookService;
    
    public StartupRunner(WebhookService webhookService) {
        this.webhookService = webhookService;
    }
    
    @Override
    public void run(String... args) {
        logger.info("Application started - executing webhook workflow...");
        webhookService.executeWorkflow();
        logger.info("Webhook workflow completed");
    }
}