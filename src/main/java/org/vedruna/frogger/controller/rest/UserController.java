package org.vedruna.frogger.controller.rest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import org.vedruna.frogger.dto.UserDTO;
import org.vedruna.frogger.persistance.model.User;
import org.vedruna.frogger.service.UserServiceI;

/***
 * Controlador de los usuarios.
 * Base: '/api/v1/user'
 * Endpoints añadidos:
 *     - GetMyUser ('/me) Petición de tipo GET que devuelve el DTO del usuario registrado
 *     - SearchUserByName (/search/name) --> Peticion de tipo GET que devuelve una lista de todos los usuarios que empiecen por name
 *     - SearchByID (/{id}) --> Petición de tipo GET que devuelve el DTO de un usuario en función de su ID
 *     - SearchUserProfile (/profile/{name}) --> Peticion de tipo GET que devuelve el DTO de un usuario en funcion de su username
 *     - DeleteById(/{id}) --> Peticion de tipo DELETE que elimina un jugador en función de su ID
 *     - FollowUser (/follow/{user_id}) --> Petición de tipo POST que sigue a un usuario
 *     - UnfollowUser (/follow/{user_id}) --> Petición de tipo DELETE que deja de seguir a un usuario
 *     - GetFollowing (/follow/{user_id}) --> Petición de tipo GET que devuelve una lista de los usuarios que está siguiendo el usuario logueado
 *     - GetFollowers (/followers/{userId}) --> Petición de tipo GET que devuelve una lista de los usuarios a los que sigue el usuario logueado
 */


@RestController
@RequestMapping("/api/v1/user")
@CrossOrigin
public class UserController {

    @Autowired
    UserServiceI userService;

    @ResponseStatus(HttpStatus.OK)
    @GetMapping("/me")
    public ResponseEntity<UserDTO> getMyUser(@AuthenticationPrincipal User user) {
        return ResponseEntity.ok(
                userService.selectMyUser(user)
        );
    }

    @GetMapping("/search")
    public ResponseEntity<Page<UserDTO>> searchUserByName(@RequestParam String name, Pageable pageable) {
        Page<UserDTO> userDTOS = userService.searchUsersByName(name, pageable);
        return ResponseEntity.ok(userDTOS);
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserDTO> searchById(@PathVariable Integer id) {
        UserDTO userDTO = userService.searchByUserId(id);
        return ResponseEntity.ok(userDTO);
    }

    @GetMapping("/profile/{name}")
    public ResponseEntity<UserDTO> searchUserProfile(@PathVariable String name) {
        UserDTO userDTO = userService.getUserProfileByName(name);
        return ResponseEntity.ok(userDTO);
    }


    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteById(@PathVariable Integer id) {
        try {
            userService.deleteById(id);
            return ResponseEntity.ok().build();
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }


    @PostMapping("/follow/{userId}")
    public ResponseEntity<?> followUser(@AuthenticationPrincipal User loggedUser, @PathVariable Integer userId) {
        try {
            userService.followUser(loggedUser, userId);
            return ResponseEntity.ok().build();
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    // Endpoint para que el usuario logueado deje de seguir a otro usuario
    @DeleteMapping("/unfollow/{userId}")
    public ResponseEntity<?> unfollowUser(@AuthenticationPrincipal User loggedUser, @PathVariable Integer userId) {
        try {
            userService.unfollowUser(loggedUser, userId);
            return ResponseEntity.ok().build();
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    // Endpoint para obtener, de forma paginada, los usuarios que sigue el usuario con id userId
    @GetMapping("/follow/{userId}")
    public ResponseEntity<Page<UserDTO>> getFollowings(@PathVariable Integer userId, Pageable pageable) {
        try {
            Page<UserDTO> followings = userService.getFollowings(userId, pageable);
            return ResponseEntity.ok(followings);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(null);
        }
    }

    // Endpoint para obtener, de forma paginada, los seguidores del usuario con id userId
    @GetMapping("/followers/{userId}")
    public ResponseEntity<Page<UserDTO>> getFollowers(@PathVariable Integer userId, Pageable pageable) {
        try {
            Page<UserDTO> followers = userService.getFollowers(userId, pageable);
            return ResponseEntity.ok(followers);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(null);
        }
    }
}