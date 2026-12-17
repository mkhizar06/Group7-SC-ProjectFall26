package model;

public class UserModel {
    public final String email;
    public final String role;
    public final String name;
    public final String registrationNumber;

    public UserModel(String email, String role, String name, String registrationNumber) {
        this.email = email;
        this.role = role;
        this.name = name;
        this.registrationNumber = registrationNumber;
    }
}