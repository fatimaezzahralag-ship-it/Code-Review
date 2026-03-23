package com.codereview.dto;

import jakarta.validation.constraints.NotBlank;
import java.util.List;

public class CodeReviewRequest {
    @NotBlank(message = "Code is required")
    private String code;

    private String language;
    private List<String> focusAreas;
    private String filename;

    public CodeReviewRequest() {
    }

    public CodeReviewRequest(String code, String language, List<String> focusAreas, String filename) {
        this.code = code;
        this.language = language;
        this.focusAreas = focusAreas;
        this.filename = filename;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getLanguage() {
        return language;
    }

    public void setLanguage(String language) {
        this.language = language;
    }

    public List<String> getFocusAreas() {
        return focusAreas;
    }

    public void setFocusAreas(List<String> focusAreas) {
        this.focusAreas = focusAreas;
    }

    public String getFilename() {
        return filename;
    }

    public void setFilename(String filename) {
        this.filename = filename;
    }
}
