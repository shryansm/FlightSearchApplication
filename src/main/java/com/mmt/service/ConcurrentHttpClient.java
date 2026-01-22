package com.mmt.service;

import com.mmt.model.ConcurrentRequest;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Service
public class ConcurrentHttpClient {
    private final ExecutorService executorService = Executors.newCachedThreadPool();

    public void invokeHttp(ConcurrentRequest request, long startTime) {
        System.out.println("Invoking  + " + request.getUrl() + " isParallel = " + request.isParallel() + " count = " + request.getCount());
        if (request.isParallel()) {
            invokeHttpParallel(request.getUrl(), request.getCount(), startTime);
        } else {
            invokeHttpSequential(request.getUrl(), request.getCount(), startTime);
        }

    }

    private void invokeHttpParallel(String url, int count, long startTime) {

        List<CompletableFuture<Void>> futures = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            CompletableFuture<Void> future = CompletableFuture.runAsync(() -> {
                invoke(url);
                long endTime = System.nanoTime();
                long timeSpan_ = (endTime - startTime)/1000000000;
                System.out.println("Total time since start = " + timeSpan_ + "s");
            }, executorService);
            futures.add(future);
        }
        CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).join();
        long endTimeParalel = System.nanoTime();
        long timeSpan = (endTimeParalel - startTime)/1000000000;
        System.out.println("Total time since start = " + timeSpan + "s");
    }

    private void invokeHttpSequential(String url, int count, long startTime) {
        while (count > 0) {
            count--;
            System.out.println("Running sequentially");
            invoke(url);
        }
        long endTime = System.nanoTime();
        long timeSpan_ = (endTime - startTime)/1000000000;
        System.out.println("Total time since start = " + timeSpan_ + "s");
    }

    private void invoke(String url) {
        try {
            Map<String, Object> requestBody = new HashMap<>();
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);
            RestTemplate restTemplate = new RestTemplate();
            ResponseEntity<String> response = restTemplate.exchange(
                    url,
                    HttpMethod.POST,
                    entity,
                    String.class
            );

            System.out.println("Url = " + url);
            System.out.println(response.getStatusCode());
        } catch (Exception e){
            System.out.println(e.getMessage());
            e.printStackTrace();
        }
    }

}
