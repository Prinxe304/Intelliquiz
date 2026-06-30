package com.aiquizs.backend.dto;

import lombok.Data;

import java.util.Map;

@Data
public class SubmitQuizRequest {
    private Map<Long, Integer> answers;
}
