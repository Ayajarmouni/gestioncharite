package ma.emsi.gestioncharite.services.interfaces;

import ma.emsi.gestioncharite.entities.User;
import java.util.List;
import java.util.Optional;

public interface UserService {

    User saveUser(User user);
    // inscription classique

    Optional<User> findByEmail(String email);
    // chercher un user par email

    Optional<User> findById(Long id);
    // chercher un user par id

    User updateUser(User user);
    // modifier le profil

    List<User> findAll();
    // liste tous les users (super-admin)

    void deleteUser(Long id);
    // supprimer un user

    boolean existsByEmail(String email);
    // vérifier si email déjà utilisé

    User findOrCreateGoogleUser(String email, String nom,
                                String prenom, String googleId, String photo);
    // créer ou récupérer un user connecté via Google OAuth
}