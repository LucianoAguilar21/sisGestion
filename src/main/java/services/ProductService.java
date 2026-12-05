package services;

import models.Product;
import models.Category;
import models.TaxRate;
import models.Supplier;
import persistence.commons.DaoFactory;

import java.util.List;

public class ProductService {


    public Product findProductById(Integer id) {
        return DaoFactory.getProductDao().findbyID(id);
    }

    public Product findProductById(long id) {
        return DaoFactory.getProductDao().findById(id);
    }

    public List<Product> findAllProducts() {
        return DaoFactory.getProductDao().findAll();
    }

    public List<Product> findProducts(String name, String code, Long id, int offset, int limit) {
        return DaoFactory.getProductDao().findPage(name, code, id, offset, limit);
    }

    public int countProducts(String name, String code, Long id) {
        return DaoFactory.getProductDao().countFiltered(name, code, id);
    }

    public List<Category> findActiveCategories() {
        return DaoFactory.getProductDao().findActiveCategories();
    }

    public List<TaxRate> findActiveTaxRates() {
        return DaoFactory.getProductDao().findActiveTaxRates();
    }

    public List<Supplier> findSuppliersForProduct(Long selectedSupplierId) {
        return DaoFactory.getProductDao().findSuppliersForProduct(selectedSupplierId);
    }

    public boolean productCodeExists(String code, long excludingId) {
        return DaoFactory.getProductDao().codeExists(code, excludingId);
    }

    public boolean barCodeExistsForOtherProduct(String code, long excludingProductId) {
        return DaoFactory.getProductDao().barCodeExistsForOtherProduct(code, excludingProductId);
    }

    public int createProduct(Product product) {
        return DaoFactory.getProductDao().insert(product);
    }

    public int updateProduct(Product product) {
        return DaoFactory.getProductDao().update(product);
    }

    public int deleteProduct(long id) {
        Product product = findProductById(id);
        return product.isNull() ? 0 : DaoFactory.getProductDao().delete(product);
    }
}
