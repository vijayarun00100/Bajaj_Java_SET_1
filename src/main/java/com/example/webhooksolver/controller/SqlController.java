package com.example.webhooksolver.controller;

import com.example.webhooksolver.service.DataLoaderService;
import com.example.webhooksolver.service.SqlProblemSolver;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/sql")
public class SqlController {
    
    @Autowired
    private SqlProblemSolver sqlProblemSolver;
    
    @Autowired
    private DataLoaderService dataLoaderService;
    
    @GetMapping("/problem")
    public ResponseEntity<Map<String, String>> getProblemDescription() {
        Map<String, String> response = new HashMap<>();
        response.put("problem", sqlProblemSolver.getMainProblemDescription());
        response.put("solution", sqlProblemSolver.solveProblem(sqlProblemSolver.getMainProblemDescription()));
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/test")
    public ResponseEntity<Map<String, Object>> testMainQuery() {
        try {
            dataLoaderService.testMainQuery();
            Map<String, Object> response = new HashMap<>();
            response.put("status", "success");
            response.put("message", "Query tested successfully. Check logs for results.");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("status", "error");
            response.put("message", "Error testing query: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
    
    @GetMapping("/data")
    public ResponseEntity<Map<String, Object>> showData() {
        try {
            dataLoaderService.showSampleData();
            Map<String, Object> response = new HashMap<>();
            response.put("status", "success");
            response.put("message", "Data displayed successfully. Check logs for details.");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("status", "error");
            response.put("message", "Error displaying data: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
    
    @PostMapping("/execute")
    public ResponseEntity<Map<String, Object>> executeCustomQuery(@RequestBody Map<String, String> request) {
        try {
            String sqlQuery = request.get("query");
            if (sqlQuery == null || sqlQuery.trim().isEmpty()) {
                Map<String, Object> response = new HashMap<>();
                response.put("status", "error");
                response.put("message", "SQL query is required");
                return ResponseEntity.badRequest().body(response);
            }
            
            String result = sqlProblemSolver.executeQuery(sqlQuery);
            Map<String, Object> response = new HashMap<>();
            response.put("status", "success");
            response.put("query", sqlQuery);
            response.put("result", result);
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("status", "error");
            response.put("message", "Error executing query: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
} 