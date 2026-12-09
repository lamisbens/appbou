package model;
public class Client {
    private String email;
    private String nom;
    private String role;

    public Client(String email, String nom, String role) {
        this.email = email;
        this.nom = nom;
        this.role = role;
    }

    public String getEmail() {
        return email;
    }

    public String getNom() {
        return nom;
    }

    public String getRole() {
        return role;
    }
}