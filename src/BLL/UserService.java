package BLL;

import DLL.UserRepository;
import java.util.List;

public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public User login(String username, String password) {
        User user = userRepository.findByUsername(username);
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
        return userRepository.findAll();
    }

    public User createUser(String username, String email, String password, UserRole role) {
        if (userRepository.findByUsername(username) != null) {
            throw new IllegalArgumentException("Username already exists: " + username);
        }
        User u = new User();
        u.setUsername(username);
        u.setEmail(email);
        u.setPasswordHash(Hash.sha256(password));
        u.setRole(role);
        u.setActive(true);
        userRepository.save(u);
        return u;
    }

    public void updateUser(User user) {
        if (userRepository.findById(user.getId()) == null) {
            throw new IllegalArgumentException("User does not exist: id=" + user.getId());
        }
        userRepository.update(user);
    }

    public void deleteUser(int id) {
        if (userRepository.findById(id) == null) {
            throw new IllegalArgumentException("User does not exist: id=" + id);
        }
        userRepository.delete(id);
    }
}
