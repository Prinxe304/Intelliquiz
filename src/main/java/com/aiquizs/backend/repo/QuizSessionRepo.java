package com.aiquizs.backend.repo;

import com.aiquizs.backend.entity.QuizSession;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface QuizSessionRepo extends JpaRepository<QuizSession, Long> {
    List<QuizSession> findByUsersIdOrderByCreatedAtDesc(Long userId);
}
