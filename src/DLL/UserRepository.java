package DLL;

import BLL.User;

import java.util.List;

public interface UserRepository {

    void save(User user);

    User findById(int id);

    User findByEmail(String email);

    User findByUsername(String username);

    List<User> findAll();

    void update(User user);

    void delete(int id);
}
