package com.origamitutor.controller;

import com.origamitutor.service.OripacService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/oripa")
public class OripacController {

    private final OripacService oripacService;

    public OripacController(OripacService oripacService) {
        this.oripacService = oripacService;
    }

    @PostMapping("/fold")
    public ResponseEntity<Map<String, Object>> fold(@RequestBody Map<String, String> request) {
        String foldContent = request.get("foldContent");
        if (foldContent == null || foldContent.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "error", "Missing foldContent"));
        }
        
        Map<String, Object> result = oripacService.foldWithORIPA(foldContent);
        return ResponseEntity.ok(result);
    }

    @PostMapping("/validate")
    public ResponseEntity<Map<String, Object>> validate(@RequestBody Map<String, String> request) {
        String foldContent = request.get("foldContent");
        if (foldContent == null || foldContent.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("valid", false, "error", "Missing foldContent"));
        }
        
        Map<String, Object> result = oripacService.validatePattern(foldContent);
        return ResponseEntity.ok(result);
    }
}
