package service;

import dao.UserDAO;
import java.util.List;

import model.User;
import model.UserRole;
public class UserService {

    private final UserDAO userDAO;

    public UserService(UserDAO userDAO) {
        this.userDAO = userDAO;
    }

    public User login(String username, String password) {
        User user = userDAO.findByUsername(username);
        if (user == null || !user.isActive()) {
            return null;
        }
        String hash = Hash.sha256(password);
        if (!hash.equals(user.getPasswordHash())) {
            return null;
        }
        return user;
    }

    public List<User> listAll() {
        return userDAO.findAll();
    }

    public User createUser(String username, String email, String password, UserRole role) {
        if (userDAO.findByUsername(username) != null) {
            throw new IllegalArgumentException("Username already exists: " + username);
        }
        User u = new User();
        u.setUsername(username);
        u.setEmail(email);
        u.setPasswordHash(Hash.sha256(password));
        u.setRole(role);
        u.setActive(true);
        userDAO.create(u);
        return u;
    }

    public void updateUser(User user) {
        if (userDAO.findById(user.getId()) == null) {
            throw new IllegalArgumentException("User does not exist: id=" + user.getId());
        }
        userDAO.update(user);
    }

    public void deleteUser(int id) {
        if (userDAO.findById(id) == null) {
            throw new IllegalArgumentException("User does not exist: id=" + id);
        }
        userDAO.delete(id);
    }
}
