package com.aiquizs.backend.repo;

import com.aiquizs.backend.entity.Question;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface QuestionRepo extends JpaRepository<Question, Long> {
    List<Question> findByQuizSessionId(Long quizSessionId);
}
