package DLL;

import BLL.Product;

import java.util.List;

public interface ProductRepository {

    void save(Product product);

    Product findById(int id);

    Product findBySku(String sku);

    List<Product> findAll();

    void update(Product product);

    void delete(int id);
}
