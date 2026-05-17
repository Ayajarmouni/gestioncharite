package ma.emsi.gestioncharite.services.impl;

import ma.emsi.gestioncharite.services.interfaces.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.user.DefaultOAuth2User;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.HashMap;

@Service
@RequiredArgsConstructor
public class CustomOAuth2UserService extends DefaultOAuth2UserService {

    private final UserService userService;

    @Override
    public OAuth2User loadUser(OAuth2UserRequest userRequest)
            throws OAuth2AuthenticationException {

        // 1. Récupérer les infos depuis Google
        OAuth2User oAuth2User = super.loadUser(userRequest);

        // 2. Extraire les attributs Google
        String email    = oAuth2User.getAttribute("email");
        String nom      = oAuth2User.getAttribute("family_name");
        String prenom   = oAuth2User.getAttribute("given_name");
        String googleId = oAuth2User.getAttribute("sub");
        String photo    = oAuth2User.getAttribute("picture");

        // 3. Créer ou retrouver l'utilisateur en base
        userService.findOrCreateGoogleUser(email, nom, prenom, googleId, photo);

        // 4. Retourner un OAuth2User avec :
        //    - l'email comme "name" (au lieu du Google ID)
        //    - le rôle USER (au lieu des scopes Google)
        Map<String, Object> attributes = new HashMap<>(oAuth2User.getAttributes());
        attributes.put("email", email); // s'assurer que l'email est bien là

        return new DefaultOAuth2User(
                List.of(new SimpleGrantedAuthority("ROLE_USER")),
                attributes,
                "email"   // ← utiliser "email" comme attribut principal (le "name")
        );
    }
}