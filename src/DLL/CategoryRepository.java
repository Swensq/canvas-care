package DLL;

import BLL.Category;

import java.util.List;

public interface CategoryRepository {

    void save(Category category);

    Category findById(int id);

    List<Category> findAll();

    void update(Category category);

    void delete(int id);
}
