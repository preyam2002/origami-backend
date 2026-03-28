package com.origamitutor.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.origamitutor.dto.FoldStep;
import com.origamitutor.dto.StepGenerationResponse;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class FoldSequenceService {

    private final ObjectMapper objectMapper = new ObjectMapper();

    public StepGenerationResponse generateSteps(String content, int maxSteps) {
        StepGenerationResponse response = new StepGenerationResponse();
        List<FoldStep> steps = new ArrayList<>();
        
        long startTime = System.currentTimeMillis();
        
        try {
            JsonNode root = objectMapper.readTree(content);
            JsonNode vertices = root.get("vertices_coords");
            JsonNode edges = root.get("edges_vertices");
            JsonNode assignments = root.get("edges_assignment");
            
            if (vertices == null || edges == null) {
                response.setSuccess(false);
                response.setError("Invalid FOLD file: missing vertices or edges");
                return response;
            }
            
            // Group edges by assignment type
            Map<String, List<Integer>> grouped = new HashMap<>();
            grouped.put("M", new ArrayList<>()); // Mountain
            grouped.put("V", new ArrayList<>()); // Valley
            grouped.put("U", new ArrayList<>()); // Unassigned
            grouped.put("B", new ArrayList<>()); // Boundary
            
            for (int i = 0; i < edges.size(); i++) {
                String assignment = assignments != null && assignments.has(i) 
                    ? assignments.get(i).asText() 
                    : "U";
                grouped.computeIfAbsent(assignment, k -> new ArrayList<>()).add(i);
            }
            
            // Generate steps for mountains and valleys
            int stepId = 1;
            
            // First, pre-fold (unassigned creases)
            if (grouped.containsKey("U") && !grouped.get("U").isEmpty()) {
                FoldStep step = new FoldStep();
                step.setId(stepId++);
                step.setType("pre-fold");
                step.setCreases(grouped.get("U"));
                step.setDescription("Pre-fold all unassigned creases");
                steps.add(step);
            }
            
            // Mountain folds
            if (grouped.containsKey("M") && !grouped.get("M").isEmpty()) {
                List<Integer> mountainCreases = grouped.get("M");
                // Group into batches of 3-4 for simpler steps
                for (int i = 0; i < mountainCreases.size(); i += 3) {
                    int end = Math.min(i + 3, mountainCreases.size());
                    List<Integer> batch = mountainCreases.subList(i, end);
                    
                    FoldStep step = new FoldStep();
                    step.setId(stepId++);
                    step.setType("mountain");
                    step.setCreases(batch);
                    
                    if (batch.size() == 1) {
                        step.setDescription("Mountain fold crease " + batch.get(0));
                    } else {
                        step.setDescription("Mountain fold creases " + batch);
                    }
                    steps.add(step);
                }
            }
            
            // Valley folds
            if (grouped.containsKey("V") && !grouped.get("V").isEmpty()) {
                List<Integer> valleyCreases = grouped.get("V");
                for (int i = 0; i < valleyCreases.size(); i += 3) {
                    int end = Math.min(i + 3, valleyCreases.size());
                    List<Integer> batch = valleyCreases.subList(i, end);
                    
                    FoldStep step = new FoldStep();
                    step.setId(stepId++);
                    step.setType("valley");
                    step.setCreases(batch);
                    
                    if (batch.size() == 1) {
                        step.setDescription("Valley fold crease " + batch.get(0));
                    } else {
                        step.setDescription("Valley fold creases " + batch);
                    }
                    steps.add(step);
                }
            }
            
            // Limit steps if needed
            if (maxSteps > 0 && steps.size() > maxSteps) {
                steps = steps.subList(0, maxSteps);
            }
            
            long endTime = System.currentTimeMillis();
            
            response.setSuccess(true);
            response.setSteps(steps);
            response.setFrameCount(steps.size() + 1); // +1 for initial state
            response.setProcessingTime(String.format("%.2fs", (endTime - startTime) / 1000.0));
            
        } catch (Exception e) {
            response.setSuccess(false);
            response.setError("Failed to generate steps: " + e.getMessage());
        }
        
        return response;
    }
}
