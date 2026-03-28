package com.origamitutor.dto;

import java.util.List;

public class ValidationResponse {
    private boolean valid;
    private List<String> errors;
    private List<String> warnings;
    private Stats stats;

    public static class Stats {
        private int creases;
        private int vertices;
        private int faces;
        private int boundaryVertices;
        private int interiorVertices;

        public int getCreases() {
            return creases;
        }

        public void setCreases(int creases) {
            this.creases = creases;
        }

        public int getVertices() {
            return vertices;
        }

        public void setVertices(int vertices) {
            this.vertices = vertices;
        }

        public int getFaces() {
            return faces;
        }

        public void setFaces(int faces) {
            this.faces = faces;
        }

        public int getBoundaryVertices() {
            return boundaryVertices;
        }

        public void setBoundaryVertices(int boundaryVertices) {
            this.boundaryVertices = boundaryVertices;
        }

        public int getInteriorVertices() {
            return interiorVertices;
        }

        public void setInteriorVertices(int interiorVertices) {
            this.interiorVertices = interiorVertices;
        }
    }

    public boolean isValid() {
        return valid;
    }

    public void setValid(boolean valid) {
        this.valid = valid;
    }

    public List<String> getErrors() {
        return errors;
    }

    public void setErrors(List<String> errors) {
        this.errors = errors;
    }

    public List<String> getWarnings() {
        return warnings;
    }

    public void setWarnings(List<String> warnings) {
        this.warnings = warnings;
    }

    public Stats getStats() {
        return stats;
    }

    public void setStats(Stats stats) {
        this.stats = stats;
    }
}
