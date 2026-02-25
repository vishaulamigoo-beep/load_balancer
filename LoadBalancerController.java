package com.spanIdea.spanIdea;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestTemplate;

import java.util.Arrays;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;


@RestController
public class LoadBalancerController {

    private final RestTemplate restTemplate = new RestTemplate();

    private final List<String> servers = Arrays.asList(
            "http://localhost:8081/api/hello",
            "http://localhost:8082/api/hello"
    );

    private final AtomicInteger counter = new AtomicInteger(0);

    @GetMapping("/forward")
    public ResponseEntity<?> proxyRequest() {
        // Round Robin Logic
        int index = counter.getAndIncrement() % servers.size();
        String targetUrl = servers.get(Math.abs(index));

        try {
            return restTemplate.getForEntity(targetUrl, Object.class);
        } catch (Exception e) {
            return ResponseEntity.status(502)
                    .body("Error communicating with service at " + targetUrl);
        }
    }
}