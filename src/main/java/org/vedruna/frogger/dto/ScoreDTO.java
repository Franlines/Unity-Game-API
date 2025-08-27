package org.vedruna.frogger.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.vedruna.frogger.persistance.model.RecordScore;

import java.time.LocalTime;

@NoArgsConstructor
@Getter
@Setter
public class ScoreDTO {
     String jugador;
     LocalTime record;

    public ScoreDTO(RecordScore score){
        jugador = score.getUser().getUsername();
        record = score.getRecordTime();
    }
}
