package org.vedruna.frogger.controller.rest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.vedruna.frogger.dto.ScoreDTO;
import org.vedruna.frogger.dto.UserDTO;
import org.vedruna.frogger.persistance.model.RecordScore;
import org.vedruna.frogger.persistance.model.User;
import org.vedruna.frogger.service.ScoreServiceI;
import org.vedruna.frogger.service.UserServiceI;


/***
 * Controlador de los records.
 * Base: '/api/v1/score'
 * Endpoints añadidos:
 *     - GetAllScores ('/all') --> Petición de tipo GET que devuelve una lista de records ordenados de forma ascendente
 *     - GetMyScore ('/me') --> Peticion de tipo GET que devuelve la puntuación del jugador logueado
 *     - CreateScore --> Peticion de tipo POST que asigna un score al jugador logueado
 *     - UpdateScore --> Peticion de tipo PUT que actualiza el score del jugador logueado
 *
 */

@RestController
@RequestMapping("/api/v1/score")
@CrossOrigin
public class ScoreController {
    @Autowired
    ScoreServiceI scoreService;

    @GetMapping("/all")
    public ResponseEntity<Page<ScoreDTO>> getAllScores(Pageable pageable) {
        Page<ScoreDTO> scores = scoreService.searchAll(pageable);
        return ResponseEntity.ok(scores);
    }

    @GetMapping("me")
    public ResponseEntity<ScoreDTO> getMyScore(@AuthenticationPrincipal User user){
        ScoreDTO scoreDTO = scoreService.searchMe(user);
        return ResponseEntity.ok(scoreDTO);
    }

    // Endpoint para crear un registro de puntuación (POST)
    @PostMapping
    public ResponseEntity<Void> createScore(@RequestBody ScoreDTO scoreDTO,
                                            @AuthenticationPrincipal User user) {
        RecordScore score = new RecordScore();
        score.setUser(user);
        score.setRecordTime(scoreDTO.getRecord());
        scoreService.postScore(score);
        return new ResponseEntity<>(HttpStatus.CREATED);
    }

    // Endpoint para actualizar el registro de puntuación (PUT)
    @PutMapping
    public ResponseEntity<Void> updateScore(@RequestBody ScoreDTO scoreDTO,
                                            @AuthenticationPrincipal User user) {
        RecordScore score = new RecordScore();
        score.setUser(user);
        score.setRecordTime(scoreDTO.getRecord());
        scoreService.putScore(score);
        return ResponseEntity.ok().build();
    }


}
