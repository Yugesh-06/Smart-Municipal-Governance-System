package com.smartgov.admin.service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.smartgov.admin.model.BudgetAllocation;

public class AdminBudgetService {
    
    // NOTE: Use the correct API port (8081) and path
    private static final String BASE_API_URL = "http://localhost:8081/api/admin/budget";
    private final HttpClient httpClient = HttpClient.newHttpClient();
    private final ObjectMapper objectMapper = new ObjectMapper();

    // --- Write Operation (Submits data) ---
    public boolean submitLocalAllocation(BudgetAllocation allocation) {
        String url = BASE_API_URL + "/local";
        try {
            String jsonPayload = objectMapper.writeValueAsString(allocation);
            
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(jsonPayload))
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            
            return response.statusCode() == 201; // 201 Created status
            
        } catch (Exception e) {
            e.printStackTrace();
            System.err.println("API connection error: " + e.getMessage());
            return false;
        }
    }
    
    // --- Read Operation (Fetches data for display) ---
    public List<BudgetAllocation> fetchAllBudgets() {
        String url = BASE_API_URL + "/all";
        
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .GET() 
                    .header("Accept", "application/json")
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            
            if (response.statusCode() == 200) {
                TypeReference<List<BudgetAllocation>> typeRef = new TypeReference<>() {};
                return objectMapper.readValue(response.body(), typeRef);
            } else if (response.statusCode() == 204) {
                return new ArrayList<>();
            } else {
                System.err.println("Failed to fetch budgets. Status: " + response.statusCode());
                return new ArrayList<>();
            }
        } catch (Exception e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }
}