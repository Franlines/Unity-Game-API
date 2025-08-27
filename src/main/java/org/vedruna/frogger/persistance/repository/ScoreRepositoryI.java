package org.vedruna.frogger.persistance.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.vedruna.frogger.persistance.model.RecordScore;
import org.vedruna.frogger.persistance.model.User;

import java.util.Optional;

@Repository
public interface ScoreRepositoryI extends JpaRepository<RecordScore, Integer> {
    Optional<RecordScore> findByUser(User user);
}
