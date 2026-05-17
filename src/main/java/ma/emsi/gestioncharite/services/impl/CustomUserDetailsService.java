package ma.emsi.gestioncharite.services.impl;

import ma.emsi.gestioncharite.entities.User;
import ma.emsi.gestioncharite.repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    /**
     * Spring Security appelle cette méthode automatiquement lors d'un login
     * classique (email + mot de passe).
     *
     * Le paramètre "username" correspond ici à l'email
     * (configuré dans SecurityConfig : .usernameParameter("email"))
     */
    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {

        // 1. Chercher l'utilisateur en base par email
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException(
                        "Aucun utilisateur trouvé avec l'email : " + email));

        // 2. Convertir notre Role enum en GrantedAuthority Spring Security
        //    Spring attend le préfixe "ROLE_" pour les hasRole()
        //    ex: Role.SUPER_ADMIN → "ROLE_SUPER_ADMIN"
        String roleAvecPrefixe = "ROLE_" + user.getRole().name();

        // 3. Retourner un UserDetails que Spring Security sait utiliser
        return new org.springframework.security.core.userdetails.User(
                user.getEmail(),
                user.getPassword() != null ? user.getPassword() : "",
                // password peut être null si connecté via Google uniquement
                List.of(new SimpleGrantedAuthority(roleAvecPrefixe))
        );
    }
}