package com.example.Bajaj_finserv.service;

import com.example.Bajaj_finserv.dto.WebhookRequest;
import com.example.Bajaj_finserv.dto.WebhookResponse;
import com.example.Bajaj_finserv.dto.SolutionRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class WebhookService {
    
    private static final Logger logger = LoggerFactory.getLogger(WebhookService.class);
    private final RestTemplate restTemplate;
    
    @Value("${webhook.generate.url:https://bfhldevapigw.healthrx.co.in/hiring/generateWebhook/JAVA}")
    private String generateWebhookUrl;
    
    @Value("${user.name:Sophia Ann Chikkala}")
    private String userName;
    
    @Value("${user.regNo:PES2UG22CS570}")
    private String userRegNo;
    
    @Value("${user.email:pes2ug22cs570@pesu.pes.edu}")
    private String userEmail;
    
    public WebhookService() {
        this.restTemplate = new RestTemplate();
    }
    
    public void executeWorkflow() {
        try {
            logger.info("Generating webhook...");
            WebhookResponse webhookResponse = generateWebhook();
            
            if (webhookResponse == null) {
                logger.error("Failed to generate webhook");
                return;
            }
            
            logger.info("Webhook generated successfully");
            logger.info("Webhook URL: {}", webhookResponse.getWebhook());
            
            String sqlQuery = getSqlQuery(userRegNo);
            logger.info("SQL Query prepared for regNo: {}", userRegNo);
            
            logger.info("Submitting solution...");
            boolean success = submitSolution(webhookResponse.getWebhook(), 
                                            webhookResponse.getAccessToken(), 
                                            sqlQuery);
            
            if (success) {
                logger.info("Solution submitted successfully!");
            } else {
                logger.error("Failed to submit solution");
            }
            
        } catch (Exception e) {
            logger.error("Error in workflow execution: {}", e.getMessage(), e);
        }
    }
    
    private WebhookResponse generateWebhook() {
        try {
            WebhookRequest request = new WebhookRequest(userName, userRegNo, userEmail);
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            
            HttpEntity<WebhookRequest> entity = new HttpEntity<>(request, headers);
            
            ResponseEntity<WebhookResponse> response = restTemplate.exchange(
                generateWebhookUrl,
                HttpMethod.POST,
                entity,
                WebhookResponse.class
            );
            
            return response.getBody();
            
        } catch (Exception e) {
            logger.error("Error generating webhook: {}", e.getMessage(), e);
            return null;
        }
    }
    
    private String getSqlQuery(String regNo) {
        String lastTwoDigits = regNo.replaceAll("\\D", ""); 
        if (lastTwoDigits.length() >= 2) {
            lastTwoDigits = lastTwoDigits.substring(lastTwoDigits.length() - 2);
        }
        
        int lastDigit = Integer.parseInt(lastTwoDigits) % 10;
        boolean isOdd = lastDigit % 2 != 0;
        
        if (isOdd) {
            return getQuestion1Query();
        } else {
            return getQuestion2Query();
        }
    }
    
    private String getQuestion1Query() {
        return """
            -- PLACEHOLDER: Replace with actual Question 1 SQL query
            -- This is for ODD last digit in regNo
            SELECT * FROM your_table WHERE condition = 'question1';
            """;
    }
    
    private String getQuestion2Query() {
        return """
            SELECT e.emp_id, e.first_name, e.last_name, d.department_name,
                (
                    RANK() OVER (
                        PARTITION BY e.department
                        ORDER BY e.DOB DESC
                    ) - 1
                ) AS younger_employee_count
            FROM employee e
            JOIN department d ON e.department = d.department_id
            ORDER BY department_name, younger_employee_count;
            """;
    }
    
    private boolean submitSolution(String webhookUrl, String accessToken, String sqlQuery) {
        try {
            SolutionRequest request = new SolutionRequest(sqlQuery);
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("Authorization", accessToken);
            
            HttpEntity<SolutionRequest> entity = new HttpEntity<>(request, headers);
            
            ResponseEntity<String> response = restTemplate.exchange(
                webhookUrl,
                HttpMethod.POST,
                entity,
                String.class
            );
            
            logger.info("Response status: {}", response.getStatusCode());
            logger.info("Response body: {}", response.getBody());
            
            return response.getStatusCode().is2xxSuccessful();
            
        } catch (Exception e) {
            logger.error("Error submitting solution: {}", e.getMessage(), e);
            return false;
        }
    }
}
