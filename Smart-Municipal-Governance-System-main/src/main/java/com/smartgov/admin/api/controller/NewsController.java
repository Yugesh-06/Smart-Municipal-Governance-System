package com.smartgov.admin.api.controller;

import java.sql.SQLException;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.smartgov.admin.entity.News;
import com.smartgov.admin.repository.NewsRepository;

@RestController
@RequestMapping("/api/v1/public")
public class NewsController {

    private final NewsRepository newsRepository = new NewsRepository();

    /**
     * Public endpoint to fetch the latest news for a given municipality.
     * URL: GET /api/v1/public/news/{municipalityId}
     */
    @GetMapping("/news/{municipalityId}")
    public ResponseEntity<?> getPublicNews(@PathVariable int municipalityId) {
        if (municipalityId <= 0) {
            return ResponseEntity.badRequest().body("Invalid municipality ID.");
        }
        
        try {
            List<News> news = newsRepository.findTop10ByMunicipalityId(municipalityId);
            
            if (news.isEmpty()) {
                return ResponseEntity.notFound().build();
            }
            
            return ResponseEntity.ok(news);
            
        } catch (SQLException e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().body("Database error retrieving news.");
        }
    }
}
