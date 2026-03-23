package com.codereview.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;
import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CodeReviewResponse {
    private String id;
    private String userId;
    private String language;
    private String filename;
    private String codeSnippet;
    private List<Map<String, Object>> issues;
    private List<String> suggestions;
    private List<String> improvements;
    private Float score;
    private String summary;
    private String createdAt;
}
