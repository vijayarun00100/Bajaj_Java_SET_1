package com.example.webhooksolver.service;

import com.example.webhooksolver.dto.SolutionRequest;
import com.example.webhooksolver.dto.WebhookRequest;
import com.example.webhooksolver.dto.WebhookResponse;
import com.example.webhooksolver.entity.SqlProblem;
import com.example.webhooksolver.repository.SqlProblemRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;

@Service
public class WebhookService {
    
    private static final Logger logger = LoggerFactory.getLogger(WebhookService.class);
    private static final String WEBHOOK_GENERATION_URL = "https://bfhldevapigw.healthrx.co.in/hiring/generateWebhook/JAVA";
    
    @Autowired
    private SqlProblemSolver sqlProblemSolver;
    
    @Autowired
    private SqlProblemRepository sqlProblemRepository;
    
    @Autowired
    private RestTemplate restTemplate;
    
    public void executeWorkflow() {
        try {
            logger.info("Starting webhook workflow execution...");
            
            // Step 1: Generate webhook
            WebhookResponse webhookResponse = generateWebhook();
            if (webhookResponse == null) {
                logger.error("Failed to generate webhook. Exiting workflow.");
                return;
            }
            
            logger.info("Webhook generated successfully: {}", webhookResponse.getWebhook());
            
            // Step 2: Solve SQL problem (specific problem about highest salary not on 1st day)
            String problemDescription = sqlProblemSolver.getMainProblemDescription();
            String sqlQuery = sqlProblemSolver.solveProblem(problemDescription);
            String result = sqlProblemSolver.executeQuery(sqlQuery);
            
            logger.info("SQL problem solved. Problem: {}", problemDescription);
            logger.info("Generated SQL Query: {}", sqlQuery);
            logger.info("Query result: {}", result);
            
            // Step 3: Store the problem and solution
            SqlProblem sqlProblem = new SqlProblem(problemDescription, webhookResponse.getWebhook());
            sqlProblem.setSqlQuery(sqlQuery);
            sqlProblem.setResult(result);
            sqlProblem.setStatus("SOLVED");
            sqlProblem.setSolvedAt(LocalDateTime.now());
            
            sqlProblemRepository.save(sqlProblem);
            logger.info("SQL problem and solution stored in database");
            
            // Step 4: Submit solution to webhook
            boolean submissionSuccess = submitSolution(webhookResponse.getWebhook(), 
                                                   webhookResponse.getAccessToken(), 
                                                   sqlQuery);
            
            if (submissionSuccess) {
                logger.info("Solution submitted successfully to webhook");
                sqlProblem.setStatus("SUBMITTED");
            } else {
                logger.error("Failed to submit solution to webhook");
                sqlProblem.setStatus("FAILED");
            }
            
            sqlProblemRepository.save(sqlProblem);
            
            logger.info("Workflow execution completed successfully!");
            
        } catch (Exception e) {
            logger.error("Error during workflow execution: ", e);
        }
    }
    
    private WebhookResponse generateWebhook() {
        try {
            WebhookRequest request = new WebhookRequest("John Doe", "REG12347", "john@example.com");
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            
            HttpEntity<WebhookRequest> entity = new HttpEntity<>(request, headers);
            
            logger.info("Sending webhook generation request to: {}", WEBHOOK_GENERATION_URL);
            logger.info("Request payload: {}", request);
            
            ResponseEntity<WebhookResponse> response = restTemplate.postForEntity(
                WEBHOOK_GENERATION_URL, 
                entity, 
                WebhookResponse.class
            );
            
            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                logger.info("Webhook generation response received: {}", response.getBody());
                return response.getBody();
            } else {
                logger.error("Failed to generate webhook. Status: {}, Body: {}", 
                           response.getStatusCode(), response.getBody());
                return null;
            }
            
        } catch (Exception e) {
            logger.error("Exception during webhook generation: ", e);
            return null;
        }
    }
    
    private boolean submitSolution(String webhookUrl, String accessToken, String sqlQuery) {
        try {
            SolutionRequest solutionRequest = new SolutionRequest(sqlQuery);
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setBearerAuth(accessToken);
            
            HttpEntity<SolutionRequest> entity = new HttpEntity<>(solutionRequest, headers);
            
            logger.info("Submitting solution to webhook: {}", webhookUrl);
            logger.info("Solution payload: {}", solutionRequest);
            
            ResponseEntity<String> response = restTemplate.postForEntity(
                webhookUrl, 
                entity, 
                String.class
            );
            
            if (response.getStatusCode().is2xxSuccessful()) {
                logger.info("Solution submitted successfully. Response: {}", response.getBody());
                return true;
            } else {
                logger.error("Failed to submit solution. Status: {}, Response: {}", 
                           response.getStatusCode(), response.getBody());
                return false;
            }
            
        } catch (Exception e) {
            logger.error("Exception during solution submission: ", e);
            return false;
        }
    }
} 