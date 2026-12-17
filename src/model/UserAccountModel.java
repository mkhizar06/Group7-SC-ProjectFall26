package model;

public class UserAccountModel {
    private final UserModel user;
    private final String password;

    public UserAccountModel(UserModel user, String password) {
        this.user = user;
        this.password = password;
    }

    public UserModel getUser() {
        return user;
    }

    public boolean passwordMatches(String candidate) {
        return PasswordHasher.matches(candidate, password);
    }
}