package ma.emsi.gestioncharite.services.impl;

import ma.emsi.gestioncharite.entities.Role;
import ma.emsi.gestioncharite.entities.User;
import ma.emsi.gestioncharite.repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import ma.emsi.gestioncharite.services.interfaces.UserService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public User saveUser(User user) {
        if (user.getPassword() != null) {
            user.setPassword(passwordEncoder.encode(user.getPassword()));
        }
        user.setRole(Role.USER);
        return userRepository.save(user);
    }

    @Override
    public Optional<User> findByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    @Override
    public Optional<User> findById(Long id) {
        return userRepository.findById(id);
    }

    @Override
    public User updateUser(User user) {
        return userRepository.save(user);
    }

    @Override
    public List<User> findAll() {
        return userRepository.findAll();
    }

    @Override
    public void deleteUser(Long id) {
        userRepository.deleteById(id);
    }

    @Override
    public boolean existsByEmail(String email) {
        return userRepository.existsByEmail(email);
    }

    @Override
    public User findOrCreateGoogleUser(String email, String nom,
                                       String prenom, String googleId, String photo) {
        return userRepository.findByEmail(email).orElseGet(() -> {
            User newUser = User.builder()
                    .email(email)
                    .nom(nom)
                    .prenom(prenom)
                    .googleId(googleId)
                    .photo(photo)
                    .role(Role.USER)
                    .build();
            return userRepository.save(newUser);
        });
    }
}