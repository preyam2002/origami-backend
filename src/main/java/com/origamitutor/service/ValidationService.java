package com.origamitutor.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.origamitutor.dto.ValidationResponse;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class ValidationService {

    private final ObjectMapper objectMapper = new ObjectMapper();
    private static final double EPSILON = 1e-6;

    public ValidationResponse validateFoldFile(String content) {
        ValidationResponse response = new ValidationResponse();
        List<String> errors = new ArrayList<>();
        List<String> warnings = new ArrayList<>();

        try {
            JsonNode root = objectMapper.readTree(content);

            JsonNode verticesCoords = root.get("vertices_coords");
            JsonNode edgesVertices = root.get("edges_vertices");

            if (verticesCoords == null || !verticesCoords.isArray()) {
                errors.add("Missing or invalid vertices_coords");
            }

            if (edgesVertices == null || !edgesVertices.isArray()) {
                errors.add("Missing or invalid edges_vertices");
            }

            ValidationResponse.Stats stats = new ValidationResponse.Stats();
            stats.setVertices(verticesCoords != null ? verticesCoords.size() : 0);
            stats.setCreases(edgesVertices != null ? edgesVertices.size() : 0);

            JsonNode facesVertices = root.get("faces_vertices");
            stats.setFaces(facesVertices != null ? facesVertices.size() : 0);

            if (verticesCoords != null && edgesVertices != null) {
                JsonNode edgesAssignment = root.get("edges_assignment");
                
                List<int[]> edges = new ArrayList<>();
                for (JsonNode edge : edgesVertices) {
                    int[] e = new int[]{edge.get(0).asInt(), edge.get(1).asInt()};
                    edges.add(e);
                }
                
                List<String> assignments = new ArrayList<>();
                if (edgesAssignment != null && edgesAssignment.isArray()) {
                    for (JsonNode a : edgesAssignment) {
                        assignments.add(a.asText());
                    }
                }
                
                // Build vertex to edges map
                Map<Integer, List<Integer>> vertexEdges = new HashMap<>();
                for (int i = 0; i < edges.size(); i++) {
                    int[] e = edges.get(i);
                    vertexEdges.computeIfAbsent(e[0], k -> new ArrayList<>()).add(i);
                    vertexEdges.computeIfAbsent(e[1], k -> new ArrayList<>()).add(i);
                }
                
                // Validate each interior vertex
                int maekawaViolations = 0;
                int kawasakiViolations = 0;
                int boundaryVertices = 0;
                int interiorVertices = 0;
                
                for (int v = 0; v < verticesCoords.size(); v++) {
                    List<Integer> incidentEdges = vertexEdges.getOrDefault(v, Collections.emptyList());
                    
                    if (incidentEdges.size() < 2) continue;
                    
                    boolean isBoundary = isBoundaryVertex(v, edges, verticesCoords.size());
                    
                    if (isBoundary) {
                        boundaryVertices++;
                    } else {
                        interiorVertices++;
                        
                        // Get angles at this vertex
                        List<Double> angles = getVertexAngles(v, incidentEdges, edges, verticesCoords);
                        
                        if (angles.size() >= 4) { // Need at least 2 pairs for Kawasaki
                            // Maekawa Theorem: |M - V| = 2
                            int mountains = 0;
                            int valleys = 0;
                            for (int edgeIdx : incidentEdges) {
                                if (edgeIdx < assignments.size()) {
                                    String a = assignments.get(edgeIdx);
                                    if ("M".equals(a)) mountains++;
                                    else if ("V".equals(a)) valleys++;
                                }
                            }
                            
                            if (!assignments.isEmpty() && mountains + valleys > 0) {
                                int diff = Math.abs(mountains - valleys);
                                if (diff != 2 && !assignments.stream().allMatch(a -> "U".equals(a))) {
                                    maekawaViolations++;
                                }
                            }
                            
                            // Kawasaki Theorem: sum of alternating angles = PI
                            Collections.sort(angles);
                            double oddSum = 0;
                            double evenSum = 0;
                            for (int i = 0; i < angles.size(); i++) {
                                if (i % 2 == 0) oddSum += angles.get(i);
                                else evenSum += angles.get(i);
                            }
                            
                            double pi = Math.PI;
                            if (!assignments.isEmpty() && !assignments.stream().allMatch(a -> "U".equals(a))) {
                                if (!areEqual(oddSum, pi, EPSILON) && !areEqual(evenSum, pi, EPSILON)) {
                                    kawasakiViolations++;
                                }
                            }
                        }
                    }
                }
                
                // Add warnings based on validation
                if (maekawaViolations > 0) {
                    warnings.add("Maekawa theorem violated at " + maekawaViolations + 
                                " vertices - pattern may not be foldable");
                }
                
                if (kawasakiViolations > 0) {
                    warnings.add("Kawasaki theorem violated at " + kawasakiViolations + 
                                " vertices - angles don't sum to PI");
                }
                
                if (assignments.isEmpty() || assignments.stream().allMatch(a -> "U".equals(a))) {
                    warnings.add("All creases are unassigned - using default folding");
                }
                
                // Check for boundary
                if (boundaryVertices == 0 && interiorVertices > 0) {
                    warnings.add("No boundary edges detected - assuming square paper");
                }
                
                stats.setBoundaryVertices(boundaryVertices);
                stats.setInteriorVertices(interiorVertices);
            }

            response.setValid(errors.isEmpty());
            response.setErrors(errors);
            response.setWarnings(warnings);
            response.setStats(stats);

        } catch (Exception e) {
            response.setValid(false);
            errors.add("Failed to parse FOLD file: " + e.getMessage());
            response.setErrors(errors);
        }

        return response;
    }
    
    private boolean isBoundaryVertex(int v, List<int[]> edges, int totalVertices) {
        // Simple heuristic: check if vertex is on the boundary
        // A proper implementation would check against the boundary edges
        return false; // For now, treat all as interior
    }
    
    private List<Double> getVertexAngles(int vertex, List<Integer> incidentEdges, 
                                         List<int[]> edges, JsonNode verticesCoords) {
        List<double[]> edgeDirections = new ArrayList<>();
        
        for (int edgeIdx : incidentEdges) {
            int[] e = edges.get(edgeIdx);
            int other = (e[0] == vertex) ? e[1] : e[0];
            
            double[] v1 = getVertexCoords(vertex, verticesCoords);
            double[] v2 = getVertexCoords(other, verticesCoords);
            
            double dx = v2[0] - v1[0];
            double dy = v2[1] - v1[1];
            double angle = Math.atan2(dy, dx);
            
            edgeDirections.add(new double[]{angle, edgeIdx});
        }
        
        // Sort by angle
        edgeDirections.sort(Comparator.comparingDouble(d -> d[0]));
        
        // Calculate angles between consecutive edges
        List<Double> angles = new ArrayList<>();
        for (int i = 0; i < edgeDirections.size(); i++) {
            double a1 = edgeDirections.get(i)[0];
            double a2 = edgeDirections.get((i + 1) % edgeDirections.size())[0];
            
            double diff = a2 - a1;
            if (diff < 0) diff += 2 * Math.PI;
            
            angles.add(diff);
        }
        
        return angles;
    }
    
    private double[] getVertexCoords(int idx, JsonNode verticesCoords) {
        JsonNode v = verticesCoords.get(idx);
        if (v == null || !v.isArray()) return new double[]{0, 0};
        return new double[]{v.get(0).asDouble(0), v.get(1).asDouble(0)};
    }
    
    private boolean areEqual(double a, double b, double epsilon) {
        return Math.abs(a - b) < epsilon;
    }
}
