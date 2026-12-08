package repository;

import model.User;
import model.UserAccount;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public class UserRepository {
    private final Map<String, UserAccount> accounts = new HashMap<>();

    public UserRepository() {
        accounts.put("student@qau.edu.pk", new UserAccount(
                new User("student@qau.edu.pk", "Student", "Demo Student", "04072413008"),
                "student123"));
        accounts.put("admin@qau.edu.pk", new UserAccount(
                new User("admin@qau.edu.pk", "Admin", "Scholarship Admin", null),
                "admin123"));
    }

    public Optional<UserAccount> findByEmail(String email) {
        return Optional.ofNullable(accounts.get(email));
    }
}