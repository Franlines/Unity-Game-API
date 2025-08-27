package org.vedruna.frogger.service;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import org.vedruna.frogger.dto.UserDTO;
import org.vedruna.frogger.persistance.model.User;
import org.vedruna.frogger.persistance.repository.UserRepositoryI;

/***
 * Servicio encargado de la lógica de los jugadores
 */
@Service
public class UserServiceImpl implements UserServiceI {

    @Autowired
    private UserRepositoryI userRepository;

    //Metodo que devuelve el DTO de un usuario
    public UserDTO selectMyUser(User user) {
        Optional<User> u = userRepository.findById(user.getUserId());
        if (u.isPresent()) {
            return new UserDTO(u.get());
        } else {
            throw new EmptyResultDataAccessException(1);
        }
    }

    //Metodo que devuelve una lista páginada de los jugadores cuyo username empiece por un string name
    @Override
    public Page<UserDTO> searchUsersByName(String name, Pageable pageable) {
        Page<User> users = userRepository.findByUsernameStartingWith(name,pageable);
        return users.map(UserDTO::new);
    }


    //Metodo que devuelve un usuario en funcion de su id
    @Override
    public UserDTO searchByUserId(Integer id) {
        Optional<User> userOptional = userRepository.findById(id);
        if (userOptional.isPresent()){
            User user = userOptional.get();
            return new UserDTO(user);
        }else {
            throw new RuntimeException("Usuario no encontrado");
        }
    }


    //Metodo que devuelve un usuario por su username
    @Override
    public UserDTO getUserProfileByName(String name) {
        Optional<User> userOptional = userRepository.findByUsername(name);
        if (userOptional.isPresent()) {
            User user = userOptional.get();
            return new UserDTO(
                    user
            );
        } else {
            throw new RuntimeException("Usuario no encontrado");
        }
    }

    //Metodo para eliminar un jugador por su id
    @Override
    public void deleteById(Integer id) {
        Optional<User> userOptional = userRepository.findById(id);
        if (userOptional.isPresent()){
            userRepository.deleteById(id);
        }else {
            throw new RuntimeException("Usuario no encontrado");
        }
    }

    //Metodo para añadir un usuarioB a la lista de usuarios seguidos por usuarioA
    //También añade dicho usuarioA a la lista de usuarios que sigue el usuarioB
    @Override
    public void followUser(User loggedUser, Integer userId) {
        Optional<User> userToFollowOpt = userRepository.findById(userId);
        if (!userToFollowOpt.isPresent()) {
            throw new RuntimeException("Usuario a seguir no encontrado");
        }
        User userToFollow = userToFollowOpt.get();

        // Evitar que el usuario se siga a sí mismo
        if (loggedUser.getUserId().equals(userToFollow.getUserId())) {
            throw new RuntimeException("No puedes seguirte a ti mismo");
        }

        // Evitar duplicados: si ya sigue al usuario, se notifica
        if (loggedUser.getUsersIFollow().contains(userToFollow)) {
            throw new RuntimeException("Ya sigues a este usuario");
        }

        loggedUser.getUsersIFollow().add(userToFollow);
        userRepository.save(loggedUser);
    }

    //Metodo para dejar de seguir a un usuario
    //Dicho usuario tambien debe dejar de ser seguido
    @Override
    public void unfollowUser(User loggedUser, Integer userId) {
        for(User user : loggedUser.getUsersIFollow()){
            if (Objects.equals(user.getUserId(), userId)){
                Optional<User> userOptional = userRepository.findById(userId);
                if (userOptional.isPresent()){
                    User presentUser = userOptional.get();
                    loggedUser.getUsersIFollow().remove(user);
                    presentUser.getFollowers().remove(loggedUser);
                    userRepository.save(presentUser);
                    userRepository.save(loggedUser);
                }
            }
        }
    }


    //Metodo que devuelve la lista de los usuarios que siguen a un jugador
    @Override
    public Page<UserDTO> getFollowings(Integer userId, Pageable pageable) {
        Optional<User> userOpt = userRepository.findById(userId);
        if (!userOpt.isPresent()){
            throw new RuntimeException("Usuario no encontrado");
        }
        User user = userOpt.get();
        List<User> followings = user.getUsersIFollow();

        int start = (int) pageable.getOffset();
        int end = Math.min((start + pageable.getPageSize()), followings.size());
        List<UserDTO> followingsDTO = followings.subList(start, end)
                .stream()
                .map(UserDTO::new)
                .collect(Collectors.toList());
        return new PageImpl<>(followingsDTO, pageable, followings.size());
    }

    //Metodo que devuelve la lista de usuarios que son seguidos por un jugador
    @Override
    public Page<UserDTO> getFollowers(Integer userId, Pageable pageable) {
        Optional<User> userOpt = userRepository.findById(userId);
        if (!userOpt.isPresent()){
            throw new RuntimeException("Usuario no encontrado");
        }
        User user = userOpt.get();
        List<User> followers = user.getFollowers();

        int start = (int) pageable.getOffset();
        int end = Math.min((start + pageable.getPageSize()), followers.size());
        List<UserDTO> followersDTO = followers.subList(start, end)
                .stream()
                .map(UserDTO::new)
                .collect(Collectors.toList());
        return new PageImpl<>(followersDTO, pageable, followers.size());
    }
}