package models;

public class User {

    private String id;
    private String name;
    private String email;
    private String password;
    private String role; // "ADMIN" or "USER"

    public User(String id, String name, String email, String password) {
        this(id, name, email, password, "USER");
    }

    public User(String id, String name, String email, String password, String role) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.password = password;
        this.role = role == null ? "USER" : role;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public boolean isAdmin() { return "ADMIN".equalsIgnoreCase(role); }

    public String toFileLine() {
        return String.format("%s|%s|%s|%s|%s", id, name, email, password, role);
    }

    @Override
    public String toString() {
        return String.format("ID: %s | %-15s | %-25s | Role: %s", id, name, email, role);
    }
}
