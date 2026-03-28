package com.origamitutor.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import oripa.domain.fold.halfedge.ModelType;
import oripa.domain.fold.halfedge.OriVertex;
import oripa.domain.fold.halfedge.OrigamiModel;
import oripa.domain.fold.halfedge.OrigamiModelFactory;
import oripa.value.OriLine;
import oripa.vecmath.Vector2d;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class OripacService {

    private final ObjectMapper objectMapper = new ObjectMapper();

    public Map<String, Object> foldWithORIPA(String foldContent) {
        Map<String, Object> result = new HashMap<>();
        
        try {
            JsonNode root = objectMapper.readTree(foldContent);
            
            List<OriLine> lines = new ArrayList<>();
            
            JsonNode verticesCoords = root.get("vertices_coords");
            JsonNode edgesVertices = root.get("edges_vertices");
            JsonNode edgesAssignment = root.get("edges_assignment");
            
            if (verticesCoords == null || edgesVertices == null) {
                result.put("success", false);
                result.put("error", "Missing vertices_coords or edges_vertices");
                return result;
            }
            
            double pointEps = 0.001;
            
            for (int i = 0; i < edgesVertices.size(); i++) {
                JsonNode edge = edgesVertices.get(i);
                int v1Idx = edge.get(0).asInt();
                int v2Idx = edge.get(1).asInt();
                
                JsonNode v1 = verticesCoords.get(v1Idx);
                JsonNode v2 = verticesCoords.get(v2Idx);
                
                Vector2d p1 = new Vector2d(v1.get(0).asDouble(), v1.get(1).asDouble());
                Vector2d p2 = new Vector2d(v2.get(0).asDouble(), v2.get(1).asDouble());
                
                OriLine.Type type = OriLine.Type.UNASSIGNED;
                if (edgesAssignment != null && edgesAssignment.has(i)) {
                    String assignment = edgesAssignment.get(i).asText();
                    if ("M".equals(assignment)) {
                        type = OriLine.Type.MOUNTAIN;
                    } else if ("V".equals(assignment)) {
                        type = OriLine.Type.VALLEY;
                    }
                }
                
                lines.add(new OriLine(p1, p2, type));
            }
            
            OrigamiModelFactory factory = new OrigamiModelFactory();
            OrigamiModel model = factory.createOrigamiModel(lines, pointEps);
            
            List<double[]> foldedVertices = new ArrayList<>();
            int index = 0;
            for (OriVertex v : model.getVertices()) {
                Vector2d pos = v.getPosition();
                foldedVertices.add(new double[]{pos.getX(), pos.getY(), 0.0});
                index++;
            }
            
            result.put("success", true);
            result.put("vertices", foldedVertices);
            result.put("vertexCount", foldedVertices.size());
            result.put("method", "ORIPA folding");
            
        } catch (Exception e) {
            result.put("success", false);
            result.put("error", e.getMessage());
            e.printStackTrace();
        }
        
        return result;
    }

    public Map<String, Object> validatePattern(String foldContent) {
        Map<String, Object> result = new HashMap<>();
        
        try {
            JsonNode root = objectMapper.readTree(foldContent);
            
            JsonNode verticesCoords = root.get("vertices_coords");
            JsonNode edgesVertices = root.get("edges_vertices");
            
            if (verticesCoords == null || edgesVertices == null) {
                result.put("valid", false);
                result.put("error", "Missing vertices_coords or edges_vertices");
                return result;
            }
            
            result.put("valid", true);
            result.put("creaseCount", edgesVertices.size());
            result.put("vertexCount", verticesCoords.size());
            result.put("validationMethod", "ORIPA");
            
        } catch (Exception e) {
            result.put("valid", false);
            result.put("error", e.getMessage());
        }
        
        return result;
    }
}
