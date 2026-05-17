package ma.emsi.gestioncharite.repositories;

import ma.emsi.gestioncharite.entities.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);
    // utilisé par Spring Security pour le login

    boolean existsByEmail(String email);
    // vérifie si l'email existe déjà avant inscription

    Optional<User> findByGoogleId(String googleId);
    // utilisé par OAuth Google
}