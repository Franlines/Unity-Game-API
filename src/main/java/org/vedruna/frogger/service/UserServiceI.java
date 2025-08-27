package org.vedruna.frogger.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import org.vedruna.frogger.dto.UserDTO;
import org.vedruna.frogger.persistance.model.User;

public interface UserServiceI {
    UserDTO selectMyUser(User user);
    Page<UserDTO> searchUsersByName(String name, Pageable pageable);
    UserDTO searchByUserId(Integer id);
    UserDTO getUserProfileByName(String name);
    void deleteById(Integer id);
    void followUser(User loggedUser, Integer userId);
    void unfollowUser(User loggedUser, Integer userId);
    Page<UserDTO> getFollowings(Integer userId, Pageable pageable);
    Page<UserDTO> getFollowers(Integer userId, Pageable pageable);
}