package com.aiquizs.backend.dto;

import lombok.Data;

import java.util.List;

@Data
public class AiQuestion {
    private String topic;
    private String questionText;
    private List<String> options;
    private int correctIndex;
    private String explanation;
}
