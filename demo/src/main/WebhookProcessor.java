package com.example.demo;

import com.example.demo.model.WebhookRequest;
import com.example.demo.model.WebhookResponse;
import com.example.demo.model.SqlSolutionRequest;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

@Component
public class WebhookProcessor implements CommandLineRunner {

    @Override
    public void run(String... args) throws Exception {
        // 1. First API call logic
        RestTemplate restTemplate = new RestTemplate();
        String generateWebhookUrl = "https://bfbldevopsgw.healthrr.co.in/hiring/generateWebhook/JAVA";

        WebhookRequest request = new WebhookRequest();
        request.setName("Your Name"); // Replace with your name
        request.setRegNo("YourRegNo"); // Replace with your regNo
        request.setEmail("you@example.com"); // Replace with your email

        WebhookResponse response = restTemplate.postForObject(
                generateWebhookUrl,
                request,
                WebhookResponse.class);

        String webhookUrl = response.getWebhookURL();
        String accessToken = response.getAccessToken();

        // 2. Final API call logic with the hard-coded SQL query
        String finalQuery = "SELECT p.AMOUNT AS SALARY, CONCAT(e.FIRST_NAME, ' ', e.LAST_NAME) AS NAME, strftime('%Y', 'now') - strftime('%Y', e.DOB) - (strftime('%m-%d', 'now') < strftime('%m-%d', e.DOB)) AS AGE, d.DEPARTMENT_NAME FROM PAYMENTS p JOIN EMPLOYEE e ON p.EMP_ID = e.EMP_ID JOIN DEPARTMENT d ON e.DEPARTMENT_ID = d.DEPARTMENT_ID WHERE CAST(strftime('%d', p.PAYMENT_TIME) AS INTEGER) != 1 ORDER BY p.AMOUNT DESC LIMIT 1;";

        SqlSolutionRequest sqlRequest = new SqlSolutionRequest();
        sqlRequest.setFinalQuery(finalQuery);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(accessToken);

        HttpEntity<SqlSolutionRequest> entity = new HttpEntity<>(sqlRequest, headers);

        ResponseEntity<String> result = restTemplate.exchange(
                "https://bfbldevopsgw.healthrr.co.in/hiring/testWebhook/JAVA",
                HttpMethod.POST,
                entity,
                String.class);

        System.out.println("Final Submission Result: " + result.getBody());
    }
}