package com.origamitutor.dto;

import java.util.List;

public class ValidationRequest {
    private String fileContent;
    private String filename;

    public String getFileContent() {
        return fileContent;
    }

    public void setFileContent(String fileContent) {
        this.fileContent = fileContent;
    }

    public String getFilename() {
        return filename;
    }

    public void setFilename(String filename) {
        this.filename = filename;
    }
}
