package com.example.webhooksolver;

import com.example.webhooksolver.service.DataLoaderService;
import com.example.webhooksolver.service.WebhookService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class WebhookSolverApplication {

    public static void main(String[] args) {
        SpringApplication.run(WebhookSolverApplication.class, args);
    }

    @Bean
    public CommandLineRunner commandLineRunner(WebhookService webhookService, DataLoaderService dataLoaderService) {
        return args -> {
            try {
                // First, show the sample data
                dataLoaderService.showSampleData();
                
                // Wait a moment for data to be fully loaded
                Thread.sleep(2000);
                
                // Then execute the main workflow
                webhookService.executeWorkflow();
            } catch (Exception e) {
                System.err.println("Error executing workflow: " + e.getMessage());
                e.printStackTrace();
            }
        };
    }
} 