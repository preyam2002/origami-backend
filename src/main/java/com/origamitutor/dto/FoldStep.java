package com.origamitutor.dto;

import java.util.List;

public class FoldStep {
    private int id;
    private String description;
    private List<Integer> creases;
    private String type;
    private List<double[]> meshVertices;

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public List<Integer> getCreases() {
        return creases;
    }

    public void setCreases(List<Integer> creases) {
        this.creases = creases;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public List<double[]> getMeshVertices() {
        return meshVertices;
    }

    public void setMeshVertices(List<double[]> meshVertices) {
        this.meshVertices = meshVertices;
    }
}
