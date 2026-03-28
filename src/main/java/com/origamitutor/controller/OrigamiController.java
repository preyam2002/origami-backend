package com.origamitutor.controller;

import com.origamitutor.dto.StepGenerationRequest;
import com.origamitutor.dto.StepGenerationResponse;
import com.origamitutor.dto.ValidationRequest;
import com.origamitutor.dto.ValidationResponse;
import com.origamitutor.service.FoldSequenceService;
import com.origamitutor.service.ValidationService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1")
@CrossOrigin(origins = "*")
public class OrigamiController {

    private final ValidationService validationService;
    private final FoldSequenceService foldSequenceService;

    public OrigamiController(ValidationService validationService, FoldSequenceService foldSequenceService) {
        this.validationService = validationService;
        this.foldSequenceService = foldSequenceService;
    }

    @PostMapping("/validate")
    public ResponseEntity<ValidationResponse> validate(@RequestBody ValidationRequest request) {
        if (request.getFileContent() == null || request.getFileContent().isEmpty()) {
            return ResponseEntity.badRequest().build();
        }

        ValidationResponse response = validationService.validateFoldFile(request.getFileContent());
        return ResponseEntity.ok(response);
    }

    @PostMapping("/generate-steps")
    public ResponseEntity<StepGenerationResponse> generateSteps(@RequestBody StepGenerationRequest request) {
        if (request.getFileContent() == null || request.getFileContent().isEmpty()) {
            return ResponseEntity.badRequest().build();
        }

        int maxSteps = request.getMaxSteps() > 0 ? request.getMaxSteps() : 50;
        StepGenerationResponse response = foldSequenceService.generateSteps(request.getFileContent(), maxSteps);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("OK");
    }
}
