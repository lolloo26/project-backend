package locali.database.service;

import io.quarkus.elytron.security.common.BcryptUtil;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import locali.database.persistence.repository.UserRepository;
import locali.database.persistence.entity.User;


import java.util.Optional;

@ApplicationScoped
public class UserServices {
    private final UserRepository userRepository;


    @Inject
    io.quarkus.security.identity.SecurityIdentity identity;

    public UserServices(UserRepository utenteRepository) {
        this.userRepository = utenteRepository;

    }

    @Transactional
    public String register(String username, String password, String confirmPassword) {
        if (!password.equals(confirmPassword)) {
            return "Le password non coincidono!";
        }
        if (userRepository.existsByUsername(username)) {
            return "Utente gia esistente!";
        }
        String passwordHash = BcryptUtil.bcryptHash(password);
        User nuovoUtente = new User();
        nuovoUtente.setUsername(username);
        nuovoUtente.setPasswordHash(passwordHash);
        nuovoUtente.setRole(User.UserRole.user);
        userRepository.persist(nuovoUtente);
        return "SUCCESS";
    }

    public String login(String username, String password) {
        Optional<User> utenteOpt = userRepository.findByUsername(username);
        if (utenteOpt.isEmpty()) {
            return "Utente non trovato!";
        }
        User utente = utenteOpt.get();
        if (!BcryptUtil.matches(password, utente.getPasswordHash())) {
            return "Password errata!";
        }
        return "SUCCESS";
    }

    public String getLoggedUsername() {
        if (identity.isAnonymous()) {
            return null;
        }
        return identity.getPrincipal().getName();
    }
    public User findByUsername(String username) {
        return userRepository.findByUsername(username).orElse(null);
    }
}