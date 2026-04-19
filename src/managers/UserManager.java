package managers;

import models.User;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class UserManager {

    private List<User> users;

    public UserManager() {
        this.users = new ArrayList<>();
    }

    public void setUsers(List<User> users) {
        this.users = users;
    }

    public List<User> getAllUsers() {
        return users;
    }

    public void addUser(User user) {
        users.add(user);
    }

    public Optional<User> findById(String id) {
        return users.stream().filter(u -> u.getId().equals(id)).findFirst();
    }

    public Optional<User> findByEmail(String email) {
        return users.stream().filter(u -> u.getEmail().equalsIgnoreCase(email)).findFirst();
    }

    public boolean emailTaken(String email) {
        return users.stream().anyMatch(u -> u.getEmail().equalsIgnoreCase(email));
    }

    public boolean deleteUser(String id) {
        return users.removeIf(u -> u.getId().equals(id));
    }

    public boolean updateUser(String id, String newName, String newEmail) {
        Optional<User> found = findById(id);
        if (found.isEmpty()) return false;

        User u = found.get();
        if (!newName.isBlank()) u.setName(newName);
        if (!newEmail.isBlank()) u.setEmail(newEmail);
        return true;
    }

    public String generateId() {
        return "U" + String.format("%03d", users.size() + 1);
    }
}
