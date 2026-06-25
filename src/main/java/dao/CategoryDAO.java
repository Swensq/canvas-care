package dao;

import model.Category;

import java.util.List;

public interface CategoryDAO {

    void create(Category category);

    Category findById(int id);

    List<Category> findAll();

    void update(Category category);

    void delete(int id);
}
