package com.origamitutor.dto;

import java.util.List;

public class StepGenerationResponse {
    private boolean success;
    private List<FoldStep> steps;
    private int frameCount;
    private String processingTime;
    private String error;

    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public List<FoldStep> getSteps() {
        return steps;
    }

    public void setSteps(List<FoldStep> steps) {
        this.steps = steps;
    }

    public int getFrameCount() {
        return frameCount;
    }

    public void setFrameCount(int frameCount) {
        this.frameCount = frameCount;
    }

    public String getProcessingTime() {
        return processingTime;
    }

    public void setProcessingTime(String processingTime) {
        this.processingTime = processingTime;
    }

    public String getError() {
        return error;
    }

    public void setError(String error) {
        this.error = error;
    }
}
