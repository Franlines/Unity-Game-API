package org.vedruna.frogger.dto;

import org.vedruna.frogger.persistance.model.User;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalTime;

@NoArgsConstructor
@Getter
@Setter
public class UserDTO {
    Integer userId;
    String username;
    String email;
    String rolName;
    Integer followers;
    Integer following;
    LocalTime puntuacion;

    public UserDTO(User user) {
        this.userId = user.getUserId();
        this.username = user.getUsername();
        this.email = user.getEmail();
        this.followers = user.getFollowers().size();
        this.following = user.getUsersIFollow().size();
        this.rolName = user.getUserRol().getRolName();
        if (user.getRecordScore() != null) {
            this.puntuacion = user.getRecordScore().getRecordTime();
        }
    }
}
