package org.vedruna.frogger.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.vedruna.frogger.dto.ScoreDTO;
import org.vedruna.frogger.persistance.model.RecordScore;
import org.vedruna.frogger.persistance.model.User;

public interface ScoreServiceI {
    Page<ScoreDTO> searchAll(Pageable pageable);
    ScoreDTO searchMe(User user);
    void postScore(RecordScore score);
    void putScore(RecordScore score);
}
