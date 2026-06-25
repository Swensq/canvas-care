package dao;

import model.User;

import java.util.List;

public interface UserDAO {

    void create(User user);

    User findById(int id);

    User findByEmail(String email);

    User findByUsername(String username);

    List<User> findAll();

    void update(User user);

    void delete(int id);
}
