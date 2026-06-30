package com.aiquizs.backend.dto;

import com.aiquizs.backend.entity.Difficulty;
import com.aiquizs.backend.entity.Question;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class GenerateQuizRequest {
    private List<String> topics; // [ Algebra , Geometry ]
    private Difficulty difficulty;
    private int questionCount;
    private Long TimeLimitSeconds;

}
