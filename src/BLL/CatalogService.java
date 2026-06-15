package BLL;

import DLL.CategoryRepository;
import DLL.ProductRepository;

import java.util.List;

public class CatalogService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;

    public CatalogService(ProductRepository productRepository,
                          CategoryRepository categoryRepository) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
    }

    /* ---- Products ---- */

    public List<Product> listProducts() {
        return productRepository.findAll();
    }

    public Product createProduct(Product product) {
        if (productRepository.findBySku(product.getSku()) != null) {
            throw new IllegalArgumentException("SKU already exists: " + product.getSku());
        }
        productRepository.save(product);
        return product;
    }

    public void updateProduct(Product product) {
        Product existing = productRepository.findById(product.getId());
        if (existing == null) {
            throw new IllegalArgumentException("Product does not exist: id=" + product.getId());
        }
        productRepository.update(product);
    }

    public void deleteProduct(int id) {
        Product existing = productRepository.findById(id);
        if (existing == null) {
            throw new IllegalArgumentException("Product does not exist: id=" + id);
        }
        productRepository.delete(id);
    }

    /* ---- Categories ---- */

    public List<Category> listCategories() {
        return categoryRepository.findAll();
    }

    public Category createCategory(String name, String description) {
        Category c = new Category();
        c.setName(name);
        c.setDescription(description);
        categoryRepository.save(c);
        return c;
    }

    public void updateCategory(Category category) {
        if (categoryRepository.findById(category.getId()) == null) {
            throw new IllegalArgumentException("Category does not exist: id=" + category.getId());
        }
        categoryRepository.update(category);
    }

    public void deleteCategory(int id) {
        if (categoryRepository.findById(id) == null) {
            throw new IllegalArgumentException("Category does not exist: id=" + id);
        }
        categoryRepository.delete(id);
    }
}
