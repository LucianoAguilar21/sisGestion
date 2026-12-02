package services;

import models.Product;
import persistence.commons.DaoFactory;

import java.util.List;

public class ProductService {


    public Product findProductById(Integer id) {
        return DaoFactory.getProductDao().findbyID(id);
    }

    public List<Product> findAllProducts() {
        return DaoFactory.getProductDao().findAll();
    }

    public List<Product> findProducts(String name, String barcode, Integer id, int offset, int limit) {
        return DaoFactory.getProductDao().findPage(name, barcode, id, offset, limit);
    }

    public int countProducts(String name, String barcode, Integer id) {
        return DaoFactory.getProductDao().countFiltered(name, barcode, id);
    }

    public int createProduct(Product product) {
        return DaoFactory.getProductDao().insert(product);
    }

    public int updateProduct(Product product) {
        return DaoFactory.getProductDao().update(product);
    }

    public int deleteProduct(Integer id) {
        Product product = findProductById(id);
        return product.isNull() ? 0 : DaoFactory.getProductDao().delete(product);
    }
}
