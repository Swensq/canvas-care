package service;

import dao.CategoryDAO;
import dao.ProductDAO;

import java.util.List;

import model.Category;
import model.Product;
public class CatalogService {

    private final ProductDAO productDAO;
    private final CategoryDAO categoryDAO;

    public CatalogService(ProductDAO productDAO,
                          CategoryDAO categoryDAO) {
        this.productDAO = productDAO;
        this.categoryDAO = categoryDAO;
    }

    public List<Product> listProducts() {
        return productDAO.findAll();
    }

    public Product createProduct(Product product) {
        if (productDAO.findBySku(product.getSku()) != null) {
            throw new IllegalArgumentException("SKU already exists: " + product.getSku());
        }
        productDAO.create(product);
        return product;
    }

    public void updateProduct(Product product) {
        Product existing = productDAO.findById(product.getId());
        if (existing == null) {
            throw new IllegalArgumentException("Product does not exist: id=" + product.getId());
        }
        productDAO.update(product);
    }

    public void deleteProduct(int id) {
        Product existing = productDAO.findById(id);
        if (existing == null) {
            throw new IllegalArgumentException("Product does not exist: id=" + id);
        }
        productDAO.delete(id);
    }

    public List<Category> listCategories() {
        return categoryDAO.findAll();
    }

    public Category createCategory(String name, String description) {
        Category c = new Category();
        c.setName(name);
        c.setDescription(description);
        categoryDAO.create(c);
        return c;
    }

    public void updateCategory(Category category) {
        if (categoryDAO.findById(category.getId()) == null) {
            throw new IllegalArgumentException("Category does not exist: id=" + category.getId());
        }
        categoryDAO.update(category);
    }

    public void deleteCategory(int id) {
        if (categoryDAO.findById(id) == null) {
            throw new IllegalArgumentException("Category does not exist: id=" + id);
        }
        categoryDAO.delete(id);
    }
}
