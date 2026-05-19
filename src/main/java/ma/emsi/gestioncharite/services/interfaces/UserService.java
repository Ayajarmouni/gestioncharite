package ma.emsi.gestioncharite.services.interfaces;

import ma.emsi.gestioncharite.entities.User;

import java.util.List;
import java.util.Optional;

public interface UserService {

    User saveUser(User user);
    // inscription classique

    Optional<User> findByEmail(String email);
    // chercher un user par email — retourne Optional<User>, toujours déballer avec .orElseThrow()

    Optional<User> findById(Long id);

    User updateUser(User user);

    List<User> findAll();

    void deleteUser(Long id);

    boolean existsByEmail(String email);

    User findOrCreateGoogleUser(String email, String nom,
                                String prenom, String googleId, String photo);
}