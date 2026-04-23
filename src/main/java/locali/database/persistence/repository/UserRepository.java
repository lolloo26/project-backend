package locali.database.persistence.repository;

import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import jakarta.enterprise.context.ApplicationScoped;
import locali.database.persistence.entity.User;

import java.util.Map;
import java.util.Optional;

@ApplicationScoped
public class UserRepository implements PanacheRepositoryBase<User, Integer> {

    public boolean existsByUsername(String username) {
        return findByUsername(username).isPresent();
    }

    public Optional<User> findByUsername(String username) {
        return find("SELECT u from User u where u.username = :username", Map.of("username", username)).firstResultOptional();
    }

    public String updateUsernameAndRole(int id, String newUsername, User.UserRole newRole) {
        User user = findById(id);
        if (user == null) {
            return "User not found";
        }

        boolean duplicateName = existsByUsername(newUsername) && !user.getUsername().equals(newUsername);
        if (duplicateName) {
            return "Username already exists";
        }

        user.setUsername(newUsername);
        user.setRole(newRole);
        return "SUCCESS";
    }
}