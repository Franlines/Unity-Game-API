package org.vedruna.frogger.service;

import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.ValidationException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.vedruna.frogger.dto.ScoreDTO;
import org.vedruna.frogger.persistance.model.RecordScore;
import org.vedruna.frogger.persistance.model.User;
import org.vedruna.frogger.persistance.repository.ScoreRepositoryI;
import org.vedruna.frogger.persistance.repository.UserRepositoryI;

import java.util.Comparator;
import java.util.List;

/***
 * Servicio encargado de la lógica de los ScoreRecord
 */
@Service
public class ScoreServiceImpl implements ScoreServiceI {

    @Autowired
    ScoreRepositoryI repositoryI;

    @Autowired
    UserRepositoryI userRepository;

    //Metodo que devuelve una lista paginada de los RecordScore ordenados de menor a mayor RecordTime
    @Override
    public Page<ScoreDTO> searchAll(Pageable pageable) {
        List<RecordScore> allScores = repositoryI.findAll();
        allScores.sort(Comparator.comparing(RecordScore::getRecordTime));

        // Aplicar paginación
        int start = (int) pageable.getOffset();
        int end = Math.min((start + pageable.getPageSize()), allScores.size());
        List<RecordScore> pageList = allScores.subList(start, end);

        // Convertir a Page y devolver
        return new PageImpl<>(pageList, pageable, allScores.size()).map(ScoreDTO::new);
    }

    //Metodo que devuelve el Record de un usuario (Lo usaremos para buscar con el usuario logueado)
    @Override
    public ScoreDTO searchMe(User user) {
        RecordScore score = repositoryI.findByUser(user)
                .orElseThrow(() -> new EntityNotFoundException("Puntuación no encontrada"))  ;
        return new ScoreDTO(score);
    }

    //Metodo para asignarle un record a un usuario en caso de que este no lo tenga previamente (
    @Override
    public void postScore(RecordScore score) {
        if (repositoryI.findByUser(score.getUser()).isPresent()) {
            throw new IllegalStateException("El registro de puntuación ya existe para este usuario.");
        }
        repositoryI.save(score);
    }

    //Metodo para actualizar un record en caso de que su RecordTime sea menor que el que tuviera el jugador.
    @Override
    public void putScore(RecordScore score) {
        // Se busca el registro existente para el usuario
        RecordScore existingScore = repositoryI.findByUser(score.getUser())
                .orElseThrow(() -> new EntityNotFoundException("Puntuación no encontrada para el usuario."));
        // Validamos que el nuevo tiempo no sea mayor que el tiempo guardado
        if (score.getRecordTime().isAfter(existingScore.getRecordTime())) {
            throw new ValidationException("El nuevo tiempo no puede ser mayor que el tiempo registrado.");
        }

        // Actualizamos el tiempo de registro si es menor
        existingScore.setRecordTime(score.getRecordTime());
        repositoryI.save(existingScore);
    }
    
}
