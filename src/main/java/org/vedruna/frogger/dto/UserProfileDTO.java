/*package org.vedruna.frogger.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.vedruna.frogger.persistance.model.User;

import java.time.LocalTime;

@NoArgsConstructor
@Getter
@Setter
public class UserProfileDTO {
    private String username;
    private String email;
    private int followingCount;
    private int followersCount;
    private LocalTime recordTime;

    public UserProfileDTO(User user) {
        this.username = user.getUsername();
        this.email = user.getEmail();
        this.followingCount = user.getUsersIFollow().size();
        this.followersCount = user.getFollowers().size();
        this.recordTime = user.getRecordScore().getRecordTime();
    }
}
*/