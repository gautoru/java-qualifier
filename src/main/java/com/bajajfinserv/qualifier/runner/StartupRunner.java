package com.bajajfinserv.qualifier.runner;

import com.bajajfinserv.qualifier.dto.SolutionRequest;
import com.bajajfinserv.qualifier.dto.WebhookRequest;
import com.bajajfinserv.qualifier.dto.WebhookResponse;
import org.springframework.boot.CommandLineRunner;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Component
public class StartupRunner implements CommandLineRunner {

    private static final String GENERATE_WEBHOOK_URL = "https://bfhldevapigw.healthrx.co.in/hiring/generateWebhook/JAVA";
    private static final String TEST_WEBHOOK_URL = "https://bfhldevapigw.healthrx.co.in/hiring/testWebhook/JAVA";

    @Override
    public void run(String... args) throws Exception {
        System.out.println("=== Starting Bajaj Finserv Health Qualifier Process ===");

        RestTemplate restTemplate = new RestTemplate();

        // Step 1: Generate webhook
        System.out.println("Step 1: Generating webhook...");
        WebhookRequest webhookRequest = new WebhookRequest(
                "Gauthami S",
                "PES2UG22CS201",
                "gauthami.somankar@gmail.com"
        );

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<WebhookRequest> webhookEntity = new HttpEntity<>(webhookRequest, headers);

        ResponseEntity<WebhookResponse> webhookResponse = restTemplate.postForEntity(
                GENERATE_WEBHOOK_URL,
                webhookEntity,
                WebhookResponse.class
        );

        WebhookResponse response = webhookResponse.getBody();
        if (response == null) {
            System.err.println("ERROR: Failed to generate webhook");
            return;
        }

        System.out.println("Webhook URL: " + response.getWebhook());
        System.out.println("Access Token received");

        // Step 2: Solve SQL problem (Question 1 - REG12347 ends in odd number)
        System.out.println("\nStep 2: Solving SQL problem...");
        String sqlQuery = "SELECT p.AMOUNT AS SALARY, CONCAT(e.FIRST_NAME, ' ', e.LAST_NAME) AS NAME, TIMESTAMPDIFF(YEAR, e.DOB, CURDATE()) AS AGE, d.DEPARTMENT_NAME FROM PAYMENTS p JOIN EMPLOYEE e ON p.EMP_ID = e.EMP_ID JOIN DEPARTMENT d ON e.DEPARTMENT = d.DEPARTMENT_ID WHERE DAY(p.PAYMENT_TIME) != 1 ORDER BY p.AMOUNT DESC LIMIT 1";

        System.out.println("SQL Query: " + sqlQuery);

        // Step 3: Submit solution
        System.out.println("\nStep 3: Submitting solution...");
        SolutionRequest solutionRequest = new SolutionRequest(sqlQuery);

        HttpHeaders solutionHeaders = new HttpHeaders();
        solutionHeaders.setContentType(MediaType.APPLICATION_JSON);
        solutionHeaders.set("Authorization", response.getAccessToken());
        HttpEntity<SolutionRequest> solutionEntity = new HttpEntity<>(solutionRequest, solutionHeaders);

        try {
            ResponseEntity<String> solutionResponse = restTemplate.postForEntity(
                    TEST_WEBHOOK_URL,
                    solutionEntity,
                    String.class
            );

            System.out.println("Submission Status: " + solutionResponse.getStatusCode());
            System.out.println("Response: " + solutionResponse.getBody());
            System.out.println("\n=== Process Completed Successfully ===");
        } catch (Exception e) {
            System.err.println("ERROR during submission: " + e.getMessage());
            e.printStackTrace();
        }
    }
}