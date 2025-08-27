package org.vedruna.frogger.persistance.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalTime;

/***
 * Entidad RecordScore
 * Variables:
 *     - ID (Integer, autoincremental, not-null)
 *     - RecordTime (LocalTime) - Tiempo record
 *     - User (User) @OneToOne - Usuario 'propietario' del record
 */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "record_scores")
public class RecordScore {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "record_id")
    private Integer recordId;

    @Column(name = "record_scorescol", nullable = false)
    private LocalTime recordTime;

    @OneToOne
    @JoinColumn(name = "users_user_id", referencedColumnName = "user_id", nullable = false)
    private User user;
}