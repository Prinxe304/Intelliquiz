package com.aiquizs.backend.repo;

import com.aiquizs.backend.entity.UserAnswer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface UserAnswerRepo extends JpaRepository<UserAnswer, Long> {
    List<UserAnswer> findByQuizSessionId(Long quizSessionId);
    long countByQuizSessionId(Long quizSessionId);
}
