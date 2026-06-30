package com.aiquizs.backend.repo;

import com.aiquizs.backend.entity.Attempt;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AttemptRepo extends JpaRepository<Attempt, Long> {

    long countByUsersId(long id);

}
